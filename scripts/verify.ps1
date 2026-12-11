# Cổng kiểm tra bắt buộc trước MỌI commit và trước khi báo "xong". Thoát mã khác 0 nếu có vi phạm.
# Chạy: .\scripts\verify.ps1   (thêm -Quick để bỏ assembleDebug khi chỉ sửa code core)
param([switch]$Quick)
$ErrorActionPreference = 'Stop'
Set-Location (Split-Path -Parent $PSScriptRoot)
$fail = @()

# 1. Quy tắc tĩnh (nhanh, chạy trước Gradle)
$kts = Get-ChildItem -Recurse -Include *.gradle.kts -File | Where-Object { $_.FullName -notmatch '\\(build|\.gradle|\.kotlin)\\' }
foreach ($f in $kts) {
    if (Select-String -Path $f.FullName -Pattern '"[A-Za-z0-9_.\-]+:[A-Za-z0-9_.\-]+:[0-9][^"]*"' -Quiet) {
        $fail += "Phiên bản ghi cứng trong $($f.Name): khai ở gradle/libs.versions.toml"
    }
}
if (Test-Path config/detekt/baseline.xml) { $fail += 'Không được tạo config/detekt/baseline.xml: sửa vi phạm, đừng giấu' }
$srcFiles = Get-ChildItem androidApp/src, core/src -Recurse -Include *.kt, *.xml -File
if ($srcFiles | Select-String -Pattern 'Tạm: Task' | Select-Object -First 1) { $fail += 'Còn mã tạm "Tạm: Task": thay bằng bản thật' }
if ($srcFiles | Select-String -Pattern 'android\.permission\.INTERNET' | Where-Object { $_.Line -notmatch 'tools:node="remove"' }) {
    $fail += 'Không được khai quyền INTERNET'
}
if (Get-ChildItem -Recurse -Include *.kt -File androidApp/src, core/src | Select-String -Pattern '@Suppress|@file:Suppress|ktlint-disable|detekt:' ) {
    Write-Host '--- Cảnh báo: có @Suppress; mỗi chỗ phải có comment lý do ngay trên đó. Liệt kê:' -ForegroundColor Yellow
    Get-ChildItem -Recurse -Include *.kt -File androidApp/src, core/src | Select-String -Pattern '@Suppress|@file:Suppress' | ForEach-Object { Write-Host ("  {0}:{1}" -f $_.Path, $_.LineNumber) }
}

# 2. Gradle: phân tích tĩnh + test + build
$tasks = @('detekt', ':core:testAndroidHostTest', ':androidApp:testDebugUnitTest')
if (-not $Quick) { $tasks += ':androidApp:assembleDebug' }
& .\gradlew.bat @tasks --continue --console=plain
if ($LASTEXITCODE -ne 0) { $fail += "Gradle thất bại (mã $LASTEXITCODE): $($tasks -join ' ')" }

# 3. Manifest sau khi gộp phải không có INTERNET (thư viện có thể tự kéo vào)
if (-not $Quick) {
    $m = Get-ChildItem androidApp/build/intermediates -Recurse -Filter AndroidManifest.xml -File |
        Where-Object { $_.FullName -match 'merged_manifest' -and $_.FullName -match 'debug' } | Select-Object -First 1
    if (-not $m) { $fail += 'Không tìm thấy merged manifest để kiểm INTERNET' }
    elseif (Select-String -Path $m.FullName -Pattern 'android\.permission\.INTERNET' -Quiet) {
        $fail += "Merged manifest có INTERNET ($($m.FullName)): loại bằng tools:node=""remove"" trong androidApp/src/main/AndroidManifest.xml"
    }
}

if ($fail.Count -gt 0) {
    Write-Host "`nVERIFY THẤT BẠI:" -ForegroundColor Red
    $fail | ForEach-Object { Write-Host "  - $_" -ForegroundColor Red }
    exit 1
}
Write-Host "`nVERIFY OK" -ForegroundColor Green
