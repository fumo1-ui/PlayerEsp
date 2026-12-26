$ErrorActionPreference="Stop"
Set-Location $PSScriptRoot
$p="$env:APPDATA\PrismLauncher"
$b="$p\java\java-runtime-epsilon\bin"
$cp=(Get-ChildItem "$p\libraries" -Recurse -Filter *.jar).FullName -join ";"
& "$b\javac.exe" -proc:none -encoding UTF-8 -classpath $cp -d classes Menu.java Keys.java Render.java HudHook.java Overlay.java BlockTools.java BlocksMenu.java MineHook.java GhostHook.java GhostMenu.java Placement.java GhostDisplayAccess.java ChunkScan.java ChunkHook.java LightHook.java CamHook.java Motion.java Lang.java
if($LASTEXITCODE){throw "Compilation failed"}
& "$b\jar.exe" cf PlayerESP-26.4.1.jar fabric.mod.json playeresp.mixins.json -C classes .
if($LASTEXITCODE){throw "Packaging failed"}
