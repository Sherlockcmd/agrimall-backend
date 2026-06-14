# Demo product images -> uploads/demo-products/01.jpg .. 24.jpg
# Same order as DemoDataInitializer.PRODUCT_TITLES (see Java source for Chinese titles).
#
# Source: https://www.pexels.com under https://www.pexels.com/license/
# Run from agrimall-backend:  powershell -ExecutionPolicy Bypass -File scripts/fetch-demo-product-images.ps1

$ErrorActionPreference = 'Stop'
$base = Join-Path $PSScriptRoot "..\uploads\demo-products"
$base = [System.IO.Path]::GetFullPath($base)
New-Item -ItemType Directory -Force -Path $base | Out-Null

function Get-PexelsJpegUrl([int]$PhotoId) {
    return "https://images.pexels.com/photos/$PhotoId/pexels-photo-$PhotoId.jpeg?auto=compress&cs=tinysrgb&w=1200"
}

# n = file 01-24; id = Pexels photo id (pick by searching product theme on pexels.com)
$pairs = @(
    @{ n = '01'; id = 2611810 }
    @{ n = '02'; id = 2966150 }
    @{ n = '03'; id = 4051441 }
    @{ n = '04'; id = 4418675 }
    @{ n = '05'; id = 4021628 }
    @{ n = '06'; id = 209401 }
    @{ n = '07'; id = 11679744 }
    @{ n = '08'; id = 2478418 }
    @{ n = '09'; id = 7676045 }
    @{ n = '10'; id = 2329440 }
    @{ n = '11'; id = 4187615 }
    @{ n = '12'; id = 4109478 }
    @{ n = '13'; id = 5947512 }
    @{ n = '14'; id = 5988273 }
    @{ n = '15'; id = 34567037 }
    @{ n = '16'; id = 4083587 }
    @{ n = '17'; id = 6646360 }
    @{ n = '18'; id = 5769376 }
    @{ n = '19'; id = 18510261 }
    @{ n = '20'; id = 9106163 }
    @{ n = '21'; id = 14877081 }
    @{ n = '22'; id = 6941017 }
    @{ n = '23'; id = 27135599 }
    @{ n = '24'; id = 4637551 }
)

$ua = 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (compatible; AgrimallDemoFetch)'
foreach ($p in $pairs) {
    $out = Join-Path $base ($p.n + '.jpg')
    $u = Get-PexelsJpegUrl $p.id
    Write-Host "Fetching $($p.n) (pexels $($p.id)) ..."
    & curl.exe -L -f -A $ua --connect-timeout 30 --max-time 120 -o $out $u
    if ($LASTEXITCODE -ne 0) { throw "curl failed for $($p.n) id=$($p.id)" }
    Start-Sleep -Milliseconds 500
}
Write-Host "Done -> $base"
