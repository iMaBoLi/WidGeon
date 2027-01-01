<# :
@echo off
rem Widgeon Builder: double-click this file to build the Android APK on Windows.
set "WB_SELF=%~f0"
start "" powershell.exe -NoProfile -ExecutionPolicy Bypass -STA -WindowStyle Hidden -Command "& ([scriptblock]::Create([IO.File]::ReadAllText($env:WB_SELF)))"
exit /b
#>

$ErrorActionPreference = 'Stop'
Add-Type -AssemblyName PresentationFramework, PresentationCore, WindowsBase

try {

# ---------------------------------------------------------------- settings
$base = Join-Path $env:LOCALAPPDATA 'WidgeonBuilder'
# The Android build tools fail on paths with non-English characters.
if ($base -match '[^\x00-\x7F]') { $base = Join-Path $env:SystemDrive 'WidgeonBuilder' }

$Cfg = @{
    Work    = $base
    SelfDir = Split-Path -Parent $env:WB_SELF
    Log     = Join-Path $base ('logs\build-' + (Get-Date -Format 'yyyyMMdd-HHmmss') + '.log')
}

$Stages = @(
    @{ Name = 'Java 17';           Weight = 14 },
    @{ Name = 'Android tools';     Weight = 10 },
    @{ Name = 'Android SDK';       Weight = 18 },
    @{ Name = 'Gradle 8.13';       Weight = 10 },
    @{ Name = 'Widgeon source';    Weight = 4 },
    @{ Name = 'Signing key';       Weight = 2 },
    @{ Name = 'Build the APK';     Weight = 42 }
)

# ---------------------------------------------------------------- worker (runs off the UI thread)
$Worker = {
    param($Sync, $Cfg, $Stages)
    $ErrorActionPreference = 'Stop'
    $ProgressPreference = 'SilentlyContinue'
    [Net.ServicePointManager]::SecurityProtocol = [Net.SecurityProtocolType]::Tls12
    Add-Type -AssemblyName System.IO.Compression.FileSystem
    try { [Console]::OutputEncoding = [Text.Encoding]::UTF8 } catch { }

    $work = $Cfg.Work
    $downloads = Join-Path $work 'downloads'
    $jdk = Join-Path $work 'jdk'
    $sdk = Join-Path $work 'sdk'
    $gradle = Join-Path $work 'gradle'
    $src = Join-Path $work 'src'
    $state = @{ Stage = 0 }

    function Emit($kind, $a, $b, $c) { $Sync.Events.Enqueue(@($kind, $a, $b, $c)) }

    function Write-Log($line) {
        Add-Content -LiteralPath $Cfg.Log -Value $line -Encoding UTF8
        Emit 'log' $line
    }

    function Set-Fraction([double]$fraction, [string]$detail) {
        $done = 0
        for ($i = 0; $i -lt $state.Stage; $i++) { $done += $Stages[$i].Weight }
        Emit 'progress' ($done + $Stages[$state.Stage].Weight * [Math]::Min(1.0, $fraction))
        if ($detail) { Emit 'step' $state.Stage 'running' $detail }
    }

    function Start-Stage($index) {
        $state.Stage = $index
        Emit 'step' $index 'running' 'Working'
        Write-Log ('==> ' + $Stages[$index].Name)
        Set-Fraction 0 ''
    }

    function Complete-Stage($detail) {
        Set-Fraction 1 ''
        Emit 'step' $state.Stage 'done' $detail
    }

    function Test-Hash($path, $hash, $algorithm) {
        (Test-Path -LiteralPath $path) -and ((Get-FileHash -LiteralPath $path -Algorithm $algorithm).Hash -ieq $hash)
    }

    # Downloads once, shows real progress and refuses a file whose checksum differs.
    function Get-File($url, $dest, $hash, $algorithm) {
        if ($hash -and (Test-Hash $dest $hash $algorithm)) { Write-Log "Using the cached $dest"; return }
        Write-Log "Downloading $url"
        $part = "$dest.part"
        $request = [Net.HttpWebRequest]::Create($url)
        $request.UserAgent = 'WidgeonBuilder'
        $response = $request.GetResponse()
        try {
            $total = $response.ContentLength
            $from = $response.GetResponseStream()
            $to = [IO.File]::Create($part)
            try {
                $buffer = New-Object byte[] 262144
                $read = 0L
                $clock = [Diagnostics.Stopwatch]::StartNew()
                while (($n = $from.Read($buffer, 0, $buffer.Length)) -gt 0) {
                    $to.Write($buffer, 0, $n)
                    $read += $n
                    if ($clock.ElapsedMilliseconds -gt 200) {
                        $mb = [Math]::Round($read / 1MB)
                        if ($total -gt 0) {
                            Set-Fraction (0.85 * $read / $total) ("Downloading, $mb of " + [Math]::Round($total / 1MB) + ' MB')
                        } else {
                            Set-Fraction 0.4 "Downloading, $mb MB"
                        }
                        $clock.Restart()
                    }
                }
            } finally { $to.Dispose(); $from.Dispose() }
        } finally { $response.Close() }
        if ($hash -and -not (Test-Hash $part $hash $algorithm)) {
            Remove-Item -LiteralPath $part -Force
            throw "The download from $url is damaged (checksum mismatch). Try again."
        }
        Move-Item -LiteralPath $part -Destination $dest -Force
    }

    # Unzips into a temporary folder, then moves the single root folder to $target.
    function Expand-To($zip, $target) {
        Set-Fraction 0.9 'Unpacking'
        $temp = Join-Path $work 'unpack'
        if (Test-Path -LiteralPath $temp) { Remove-Item -LiteralPath $temp -Recurse -Force }
        [IO.Compression.ZipFile]::ExtractToDirectory($zip, $temp)
        $root = Get-ChildItem -LiteralPath $temp -Directory | Select-Object -First 1
        if (Test-Path -LiteralPath $target) { Remove-Item -LiteralPath $target -Recurse -Force }
        New-Item -ItemType Directory -Force -Path (Split-Path -Parent $target) | Out-Null
        Move-Item -LiteralPath $root.FullName -Destination $target
        Remove-Item -LiteralPath $temp -Recurse -Force
    }

    # Runs a program through a small .cmd file, which keeps quoting and redirection reliable.
    function Invoke-Tool($exe, $arguments, $onLine) {
        $script = Join-Path $work 'run.cmd'
        $lines = [string[]]@('@echo off', 'chcp 65001 >nul', "call `"$exe`" $arguments 2>&1", 'exit /b %errorlevel%')
        [IO.File]::WriteAllLines($script, $lines, (New-Object Text.UTF8Encoding($false)))
        & $env:ComSpec /d /c $script | ForEach-Object {
            Write-Log $_
            if ($onLine) { & $onLine $_ }
        }
        if ($LASTEXITCODE -ne 0) { throw "$(Split-Path -Leaf $exe) stopped with code $LASTEXITCODE. Open the log for the reason." }
    }

    try {
        New-Item -ItemType Directory -Force -Path $work, $downloads, (Split-Path -Parent $Cfg.Log) | Out-Null
        $drive = New-Object IO.DriveInfo ([IO.Path]::GetPathRoot($work))
        if (-not (Test-Path -LiteralPath $sdk) -and $drive.AvailableFreeSpace -lt 6GB) {
            throw "Less than 6 GB is free on drive $($drive.Name). Free some space and try again."
        }

        # 1. Java
        Start-Stage 0
        if (-not (Test-Path -LiteralPath (Join-Path $jdk 'bin\java.exe'))) {
            $zip = Join-Path $downloads 'jdk17.zip'
            Get-File 'https://github.com/adoptium/temurin17-binaries/releases/download/jdk-17.0.21.1%2B2/OpenJDK17U-jdk_x64_windows_hotspot_17.0.21.1_2.zip' $zip 'eafba0944f777abdc74d5aad16049c9b5a1275b6ce99e2939ba9f7f3e6f08c87' 'SHA256'
            Expand-To $zip $jdk
        }
        $env:JAVA_HOME = $jdk
        Complete-Stage 'Ready'

        # 2. Android command line tools
        Start-Stage 1
        $manager = Join-Path $sdk 'cmdline-tools\latest\bin\sdkmanager.bat'
        if (-not (Test-Path -LiteralPath $manager)) {
            $zip = Join-Path $downloads 'cmdline-tools.zip'
            Get-File 'https://dl.google.com/android/repository/commandlinetools-win-13114758_latest.zip' $zip '54a582f3bf73e04253602f2d1c80bd5868aac115' 'SHA1'
            Expand-To $zip (Join-Path $sdk 'cmdline-tools\latest')
        }
        $env:ANDROID_HOME = $sdk
        $env:ANDROID_SDK_ROOT = $sdk
        Complete-Stage 'Ready'

        # 3. SDK packages (the user accepted the license in the window)
        Start-Stage 2
        $yes = Join-Path $work 'yes.txt'
        [IO.File]::WriteAllText($yes, ("y`r`n" * 100))
        Set-Fraction 0.1 'Accepting licenses'
        Invoke-Tool $manager "--sdk_root=`"$sdk`" --licenses < `"$yes`""
        Set-Fraction 0.3 'Installing platform 36 and build tools'
        Invoke-Tool $manager "--sdk_root=`"$sdk`" `"platform-tools`" `"platforms;android-36`" `"build-tools;35.0.0`" < `"$yes`""
        Complete-Stage 'Platform 36 installed'

        # 4. Gradle
        Start-Stage 3
        $gradleBat = Join-Path $gradle 'bin\gradle.bat'
        if (-not (Test-Path -LiteralPath $gradleBat)) {
            $zip = Join-Path $downloads 'gradle-8.13-bin.zip'
            Get-File 'https://services.gradle.org/distributions/gradle-8.13-bin.zip' $zip '20f1b1176237254a6fc204d8434196fa11a4cfb387567519c61556e8710aed78' 'SHA256'
            Expand-To $zip $gradle
        }
        Complete-Stage 'Ready'

        # 5. Source code: the folder next to this file if it is a copy of the project, otherwise GitHub.
        Start-Stage 4
        if (Test-Path -LiteralPath (Join-Path $Cfg.SelfDir 'settings.gradle.kts')) {
            if (Test-Path -LiteralPath $src) { Remove-Item -LiteralPath $src -Recurse -Force }
            New-Item -ItemType Directory -Force -Path $src | Out-Null
            foreach ($name in 'app', 'build.gradle.kts', 'settings.gradle.kts', 'gradle.properties') {
                Copy-Item -LiteralPath (Join-Path $Cfg.SelfDir $name) -Destination $src -Recurse -Force
            }
            $old = Join-Path $src 'app\build'
            if (Test-Path -LiteralPath $old) { Remove-Item -LiteralPath $old -Recurse -Force }
            $origin = 'Copied from this folder'
        } else {
            $zip = Join-Path $downloads 'widgeon-source.zip'
            Get-File 'https://github.com/iMaBoLi/WidGeon/archive/refs/heads/main.zip' $zip $null $null
            Expand-To $zip $src
            $origin = 'Downloaded from GitHub'
        }
        [IO.File]::WriteAllText((Join-Path $src 'local.properties'), ('sdk.dir=' + ($sdk -replace '\\', '/').Replace(':', '\:')))
        $version = [regex]::Match([IO.File]::ReadAllText((Join-Path $src 'app\build.gradle.kts')), 'versionName\s*=\s*"([^"]+)"').Groups[1].Value
        Complete-Stage "$origin, version $version"

        # 6. Signing key: created once and reused, so later versions install over this one.
        Start-Stage 5
        $signing = Join-Path $work 'signing'
        $keystore = Join-Path $signing 'widgeon-release.p12'
        $secret = Join-Path $signing 'password.txt'
        New-Item -ItemType Directory -Force -Path $signing | Out-Null
        if ((Test-Path -LiteralPath $keystore) -and (Test-Path -LiteralPath $secret)) {
            $env:KEYSTORE_PASSWORD = [IO.File]::ReadAllText($secret).Trim()
            $keyDetail = 'Using your existing key'
        } else {
            if (Test-Path -LiteralPath $keystore) { throw "The password file for $keystore is missing. Restore it, or delete the key to make a new one." }
            $bytes = New-Object byte[] 24
            (New-Object Security.Cryptography.RNGCryptoServiceProvider).GetBytes($bytes)
            $env:KEYSTORE_PASSWORD = -join ($bytes | ForEach-Object { $_.ToString('x2') })
            [IO.File]::WriteAllText($secret, $env:KEYSTORE_PASSWORD)
            Invoke-Tool (Join-Path $jdk 'bin\keytool.exe') "-genkeypair -keystore `"$keystore`" -storetype PKCS12 -alias widgeon -keyalg RSA -keysize 3072 -validity 10950 -dname CN=Widgeon -storepass:env KEYSTORE_PASSWORD -keypass:env KEYSTORE_PASSWORD"
            $keyDetail = 'New key created'
        }
        $env:KEYSTORE_FILE = $keystore
        Complete-Stage $keyDetail

        # 7. Build
        Start-Stage 6
        $env:GRADLE_USER_HOME = Join-Path $work 'gradle-home'
        $gradleRun = @{ Tasks = 0 }
        Set-Fraction 0.02 'Fetching libraries (slow the first time)'
        Invoke-Tool $gradleBat "-p `"$src`" assembleRelease --no-daemon --console=plain" {
            param($line)
            if ($line -like '> Task *') {
                $gradleRun.Tasks++
                Set-Fraction ([Math]::Min(0.95, $gradleRun.Tasks / 48)) ($line.Substring(7))
            }
        }
        $built = Join-Path $src 'app\build\outputs\apk\release\app-release.apk'
        if (-not (Test-Path -LiteralPath $built)) { throw 'Gradle finished but no APK was produced. Open the log for the reason.' }
        $apk = Join-Path ([Environment]::GetFolderPath('Desktop')) "Widgeon-$version.apk"
        Copy-Item -LiteralPath $built -Destination $apk -Force
        Complete-Stage 'Saved to your desktop'
        Emit 'done' $apk
    } catch {
        Write-Log ('ERROR: ' + $_.Exception.Message)
        Emit 'step' $state.Stage 'failed' 'Failed'
        Emit 'fail' $_.Exception.Message
    }
}

$Installer = {
    param($Sync, $Adb, $Apk)
    $output = (& $Adb install -r $Apk 2>&1 | Out-String).Trim()
    if ($LASTEXITCODE -eq 0) {
        $Sync.Events.Enqueue(@('installed', 'Installed on your phone.'))
    } else {
        $Sync.Events.Enqueue(@('log', $output))
        $Sync.Events.Enqueue(@('installed', 'Install failed. Connect one phone by USB, turn on USB debugging, accept the prompt on the phone and try again.'))
    }
}

# ---------------------------------------------------------------- window
$xaml = @'
<Window xmlns="http://schemas.microsoft.com/winfx/2006/xaml/presentation"
        xmlns:x="http://schemas.microsoft.com/winfx/2006/xaml"
        Title="Widgeon Builder" Width="980" Height="680" MinWidth="900" MinHeight="640"
        WindowStartupLocation="CenterScreen" Background="#0B2027" Foreground="#F5F8F9"
        FontFamily="Segoe UI" FontSize="14" UseLayoutRounding="True">
  <Window.Resources>
    <Style x:Key="Focus">
      <Setter Property="Control.Template">
        <Setter.Value>
          <ControlTemplate><Rectangle Margin="-4" Stroke="#F5F8F9" StrokeThickness="2" RadiusX="14" RadiusY="14"/></ControlTemplate>
        </Setter.Value>
      </Setter>
    </Style>
    <Style TargetType="Button">
      <Setter Property="Foreground" Value="#F5F8F9"/>
      <Setter Property="Background" Value="#1B4450"/>
      <Setter Property="MinHeight" Value="44"/>
      <Setter Property="Padding" Value="20,0"/>
      <Setter Property="Margin" Value="0,0,12,0"/>
      <Setter Property="FontWeight" Value="SemiBold"/>
      <Setter Property="Cursor" Value="Hand"/>
      <Setter Property="FocusVisualStyle" Value="{StaticResource Focus}"/>
      <Setter Property="Template">
        <Setter.Value>
          <ControlTemplate TargetType="Button">
            <Border x:Name="b" Background="{TemplateBinding Background}" CornerRadius="12" Padding="{TemplateBinding Padding}">
              <ContentPresenter HorizontalAlignment="Center" VerticalAlignment="Center"/>
            </Border>
            <ControlTemplate.Triggers>
              <Trigger Property="IsMouseOver" Value="True"><Setter TargetName="b" Property="Opacity" Value="0.88"/></Trigger>
              <Trigger Property="IsPressed" Value="True"><Setter TargetName="b" Property="Opacity" Value="0.72"/></Trigger>
              <Trigger Property="IsEnabled" Value="False"><Setter TargetName="b" Property="Opacity" Value="0.38"/></Trigger>
            </ControlTemplate.Triggers>
          </ControlTemplate>
        </Setter.Value>
      </Setter>
    </Style>
  </Window.Resources>
  <Grid Margin="32">
    <Grid.ColumnDefinitions><ColumnDefinition Width="340"/><ColumnDefinition Width="*"/></Grid.ColumnDefinitions>
    <Grid.RowDefinitions><RowDefinition Height="*"/><RowDefinition Height="Auto"/></Grid.RowDefinitions>

    <StackPanel VerticalAlignment="Center" Margin="0,0,32,0">
      <Grid Width="290" Height="290">
        <Ellipse Fill="#12323C"/>
        <Ellipse Width="262" Height="262" Stroke="#1B4450" StrokeThickness="14"/>
        <Ellipse x:Name="Ring" Width="262" Height="262" Stroke="#F4C55C" StrokeThickness="14"
                 StrokeDashArray="0 1000" RenderTransformOrigin="0.5,0.5">
          <Ellipse.RenderTransform><RotateTransform Angle="-90"/></Ellipse.RenderTransform>
        </Ellipse>
        <Canvas x:Name="Ticks" Width="290" Height="290"/>
        <Canvas x:Name="Hand" Width="290" Height="290" RenderTransformOrigin="0.5,0.5" Visibility="Hidden">
          <Canvas.RenderTransform><RotateTransform/></Canvas.RenderTransform>
          <Ellipse Canvas.Left="139" Canvas.Top="45" Width="12" Height="12" Fill="#A9CBDD"/>
        </Canvas>
        <TextBlock x:Name="Percent" Text="0%" FontFamily="Bahnschrift" FontSize="68"
                   HorizontalAlignment="Center" VerticalAlignment="Center"/>
      </Grid>
      <TextBlock x:Name="Status" Text="Ready to build" FontSize="17" Foreground="#A9CBDD"
                 TextAlignment="Center" TextWrapping="Wrap" Margin="0,20,0,0" MinHeight="72"
                 AutomationProperties.LiveSetting="Polite"/>
    </StackPanel>

    <Grid Grid.Column="1">
      <Grid.RowDefinitions><RowDefinition Height="Auto"/><RowDefinition Height="*"/></Grid.RowDefinitions>
      <DockPanel Margin="0,0,0,16">
        <Button x:Name="LogButton" DockPanel.Dock="Right" Content="Show log" Margin="12,0,0,0" VerticalAlignment="Center"/>
        <StackPanel>
          <TextBlock Text="Widgeon Builder" FontFamily="Bahnschrift" FontSize="34"/>
          <TextBlock Text="Builds the Android app on this PC, from an empty machine to an APK."
                     Foreground="#A9CBDD" TextWrapping="Wrap"/>
        </StackPanel>
      </DockPanel>
      <ScrollViewer Grid.Row="1" VerticalScrollBarVisibility="Auto" x:Name="StepsView">
        <StackPanel x:Name="Steps"/>
      </ScrollViewer>
      <TextBox x:Name="LogBox" Grid.Row="1" Visibility="Collapsed" IsReadOnly="True" Background="#061419"
               Foreground="#D3E6EF" BorderThickness="0" Padding="12" FontFamily="Consolas" FontSize="12"
               VerticalScrollBarVisibility="Auto" HorizontalScrollBarVisibility="Auto"
               AutomationProperties.Name="Build log"/>
    </Grid>

    <StackPanel Grid.Row="1" Grid.ColumnSpan="2" Margin="0,20,0,0">
      <CheckBox x:Name="Accept" Foreground="#F5F8F9" Margin="0,0,0,14" VerticalContentAlignment="Center">
        <TextBlock TextWrapping="Wrap">
          I accept the <Hyperlink x:Name="License" Foreground="#F4C55C" NavigateUri="https://developer.android.com/studio/terms">Android SDK license</Hyperlink>. The first build downloads about 1.5 GB.
        </TextBlock>
      </CheckBox>
      <StackPanel Orientation="Horizontal">
        <Button x:Name="Build" Content="Build APK" Background="#F4C55C" Foreground="#0B2027" MinWidth="170" IsEnabled="False" IsDefault="True"/>
        <Button x:Name="Cancel" Content="Cancel" Visibility="Collapsed"/>
        <Button x:Name="Open" Content="Show APK" IsEnabled="False"/>
        <Button x:Name="Install" Content="Install on phone" IsEnabled="False"/>
      </StackPanel>
    </StackPanel>
  </Grid>
</Window>
'@

$window = [Windows.Markup.XamlReader]::Parse($xaml)
$ui = @{}
foreach ($name in 'Ring','Ticks','Hand','Percent','Status','LogButton','StepsView','Steps','LogBox','Accept','License','Build','Cancel','Open','Install') {
    $ui[$name] = $window.FindName($name)
}

$brush = New-Object Windows.Media.BrushConverter
function Paint($hex) { $brush.ConvertFromString($hex) }
$motion = [Windows.SystemParameters]::ClientAreaAnimation

# twelve hour marks inside the ring
for ($i = 0; $i -lt 12; $i++) {
    $tick = New-Object Windows.Shapes.Rectangle
    $tick.Width = 3; $tick.Height = 10; $tick.Fill = Paint '#A9CBDD'; $tick.Opacity = 0.5
    [Windows.Controls.Canvas]::SetLeft($tick, 143.5)
    [Windows.Controls.Canvas]::SetTop($tick, 34)
    $tick.RenderTransform = New-Object Windows.Media.RotateTransform(($i * 30), 1.5, 111)
    [void]$ui.Ticks.Children.Add($tick)
}

$rows = @()
foreach ($stage in $Stages) {
    $row = New-Object Windows.Controls.Border
    $row.CornerRadius = 12; $row.Padding = '14,9'; $row.Margin = '0,0,0,6'; $row.Background = Paint '#12323C'
    $panel = New-Object Windows.Controls.DockPanel
    $dot = New-Object Windows.Shapes.Ellipse
    $dot.Width = 12; $dot.Height = 12; $dot.Margin = '0,0,14,0'; $dot.StrokeThickness = 2
    $dot.Stroke = Paint '#A9CBDD'; $dot.Fill = Paint '#00000000'
    $title = New-Object Windows.Controls.TextBlock
    $title.Text = $stage.Name; $title.FontWeight = 'SemiBold'; $title.VerticalAlignment = 'Center'; $title.Width = 140
    $detail = New-Object Windows.Controls.TextBlock
    $detail.Text = 'Waiting'; $detail.Foreground = Paint '#A9CBDD'; $detail.TextAlignment = 'Right'
    $detail.TextTrimming = 'CharacterEllipsis'; $detail.VerticalAlignment = 'Center'
    [void]$panel.Children.Add($dot); [void]$panel.Children.Add($title); [void]$panel.Children.Add($detail)
    $row.Child = $panel
    [void]$ui.Steps.Children.Add($row)
    $rows += @{ Row = $row; Dot = $dot; Detail = $detail }
}

function Set-Step($index, $stepState, $text) {
    $r = $rows[$index]
    $r.Detail.Text = $text
    $color = @{ waiting = '#A9CBDD'; running = '#F4C55C'; done = '#4FD1B0'; failed = '#FF8A80' }[$stepState]
    $r.Dot.Stroke = Paint $color
    $r.Dot.Fill = if ($stepState -eq 'done' -or $stepState -eq 'failed') { Paint $color } else { Paint '#00000000' }
    $r.Row.Background = if ($stepState -eq 'running') { Paint '#1B4450' } else { Paint '#12323C' }
    if ($stepState -eq 'running') { $r.Row.BringIntoView() }
}

function Set-Progress([double]$percent) {
    # Dash lengths are measured in stroke widths: pi * (262 - 14) / 14.
    $length = 55.65 * $percent / 100
    $dash = New-Object Windows.Media.DoubleCollection
    $dash.Add($length); $dash.Add(1000)
    $ui.Ring.StrokeDashArray = $dash
    $ui.Percent.Text = [string][Math]::Floor($percent) + '%'
}

$App = @{ Sync = $null; Shell = $null; Apk = $null; Busy = $false }
# Each run gets its own queue, so a cancelled run cannot report into the next one.
function New-Sync {
    [hashtable]::Synchronized(@{ Events = New-Object 'System.Collections.Concurrent.ConcurrentQueue[object]' })
}
$App.Sync = New-Sync

function Set-Busy([bool]$busy) {
    $App.Busy = $busy
    $ui.Build.IsEnabled = (-not $busy) -and $ui.Accept.IsChecked
    $ui.Accept.IsEnabled = -not $busy
    $ui.Cancel.Visibility = if ($busy) { 'Visible' } else { 'Collapsed' }
    $ui.Open.IsEnabled = (-not $busy) -and $App.Apk
    $ui.Install.IsEnabled = (-not $busy) -and $App.Apk
    $spin = [Windows.Media.RotateTransform]::AngleProperty
    if ($busy -and $motion) {
        $turn = New-Object Windows.Media.Animation.DoubleAnimation(0, 360, (New-Object Windows.Duration([TimeSpan]::FromSeconds(4))))
        $turn.RepeatBehavior = [Windows.Media.Animation.RepeatBehavior]::Forever
        $ui.Hand.Visibility = 'Visible'
        $ui.Hand.RenderTransform.BeginAnimation($spin, $turn)
    } else {
        $ui.Hand.RenderTransform.BeginAnimation($spin, $null)
        $ui.Hand.Visibility = 'Hidden'
    }
}

function Start-Background($script, $arguments) {
    if ($App.Shell) { $App.Shell.Dispose() }
    $App.Shell = [powershell]::Create()
    [void]$App.Shell.AddScript($script.ToString())
    foreach ($argument in $arguments) { [void]$App.Shell.AddArgument($argument) }
    [void]$App.Shell.BeginInvoke()
}

function Stop-Background {
    # Ends Gradle, Java and sdkmanager together with everything they started.
    $ErrorActionPreference = 'Continue'
    # conhost.exe is this window's own console host, so it stays.
    Get-CimInstance Win32_Process -Filter "ParentProcessId=$PID" |
        Where-Object { $_.Name -ne 'conhost.exe' } |
        ForEach-Object { & taskkill.exe /T /F /PID $_.ProcessId 2>&1 | Out-Null }
    if ($App.Shell) { [void]$App.Shell.BeginStop($null, $null) }
    $App.Shell = $null
    $App.Sync = New-Sync
}

$timer = New-Object Windows.Threading.DispatcherTimer
$timer.Interval = [TimeSpan]::FromMilliseconds(120)
$timer.Add_Tick({
    $item = $null
    $lines = New-Object Text.StringBuilder
    for ($i = 0; $i -lt 400 -and $App.Sync.Events.TryDequeue([ref]$item); $i++) {
        switch ($item[0]) {
            'log'       { [void]$lines.AppendLine([string]$item[1]) }
            'progress'  { Set-Progress $item[1] }
            'step'      {
                Set-Step $item[1] $item[2] $item[3]
                if ($item[2] -eq 'running') { $ui.Status.Text = $Stages[$item[1]].Name }
            }
            'done'      {
                $App.Apk = $item[1]
                Set-Progress 100
                $ui.Status.Text = "Done. The APK is on your desktop."
                Set-Busy $false
                $ui.Build.Content = 'Build again'
            }
            'fail'      {
                $ui.Status.Text = [string]$item[1]
                Set-Busy $false
                $ui.Build.Content = 'Try again'
            }
            'installed' { $ui.Status.Text = $item[1]; Set-Busy $false }
        }
    }
    if ($lines.Length -gt 0) {
        if ($ui.LogBox.Text.Length -gt 200000) { $ui.LogBox.Text = $ui.LogBox.Text.Substring(100000) }
        $ui.LogBox.AppendText($lines.ToString())
        $ui.LogBox.ScrollToEnd()
    }
})

$ui.Accept.Add_Click({ $ui.Build.IsEnabled = [bool]$ui.Accept.IsChecked -and -not $App.Busy })
$ui.License.Add_RequestNavigate({ param($sender, $e) Start-Process $e.Uri.AbsoluteUri; $e.Handled = $true })
$ui.LogButton.Add_Click({
    if ($ui.LogBox.Visibility -eq 'Visible') {
        $ui.LogBox.Visibility = 'Collapsed'; $ui.StepsView.Visibility = 'Visible'; $ui.LogButton.Content = 'Show log'
    } else {
        $ui.LogBox.Visibility = 'Visible'; $ui.StepsView.Visibility = 'Collapsed'; $ui.LogButton.Content = 'Show steps'
        $ui.LogBox.ScrollToEnd()
    }
})
$ui.Build.Add_Click({
    $App.Apk = $null
    for ($i = 0; $i -lt $Stages.Count; $i++) { Set-Step $i 'waiting' 'Waiting' }
    Set-Progress 0
    $ui.LogBox.Clear()
    Set-Busy $true
    $App.Sync = New-Sync
    Start-Background $Worker @($App.Sync, $Cfg, $Stages)
})
$ui.Cancel.Add_Click({
    Stop-Background
    Set-Busy $false
    $ui.Status.Text = 'Cancelled. Finished downloads are kept for next time.'
})
$ui.Open.Add_Click({ Start-Process explorer.exe "/select,`"$($App.Apk)`"" })
$ui.Install.Add_Click({
    Set-Busy $true
    $ui.Status.Text = 'Installing on your phone'
    Start-Background $Installer @($App.Sync, (Join-Path $Cfg.Work 'sdk\platform-tools\adb.exe'), $App.Apk)
})
$window.Add_Closing({
    param($sender, $e)
    if ($App.Busy) {
        $answer = [Windows.MessageBox]::Show('A build is running. Stop it and close?', 'Widgeon Builder', 'YesNo', 'Question')
        if ($answer -ne 'Yes') { $e.Cancel = $true; return }
        Stop-Background
    }
})

$timer.Start()
[void]$window.ShowDialog()
$timer.Stop()

} catch {
    [void][Windows.MessageBox]::Show($_.Exception.Message + "`n`n" + $_.InvocationInfo.PositionMessage, 'Widgeon Builder could not start')
}
