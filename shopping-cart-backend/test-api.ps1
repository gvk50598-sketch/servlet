#!/usr/bin/env pwsh

# Shopping Cart Backend API - PowerShell Test Script

$BaseURL = "http://localhost:8080/shopping-cart/api"
$Results = @()

function Test-Endpoint {
    param(
        [string]$Name,
        [string]$Method,
        [string]$URL,
        [hashtable]$Headers = $null,
        [string]$Body = $null
    )
    
    try {
        if ($Method -eq "GET" -or $Method -eq "DELETE") {
            $Response = Invoke-WebRequest -Uri $URL -Method $Method -ErrorAction Stop
        } else {
            $Response = Invoke-WebRequest -Uri $URL -Method $Method -Headers $Headers -Body $Body -ErrorAction Stop
        }
        
        $Result = [PSCustomObject]@{
            Test = $Name
            Status = "PASS"
            StatusCode = $Response.StatusCode
            Response = $Response.Content | ConvertFrom-Json | ConvertTo-Json -Compress
        }
    } catch {
        $Result = [PSCustomObject]@{
            Test = $Name
            Status = "FAIL"
            StatusCode = $_.Exception.Response.StatusCode.Value
            Error = $_.Exception.Message
        }
    }
    
    $Results += $Result
    return $Result
}

Write-Host "================================" -ForegroundColor Cyan
Write-Host "Shopping Cart Backend API Tests" -ForegroundColor Cyan
Write-Host "================================" -ForegroundColor Cyan
Write-Host "Base URL: $BaseURL`n" -ForegroundColor Yellow

$headers = @{ "Content-Type" = "application/json" }

# Test 1: Get All Products
Write-Host "[TEST 1] Get All Products" -ForegroundColor Magenta
$test1 = Test-Endpoint -Name "Get All Products" -Method "GET" -URL "$BaseURL/products"
Write-Host "Status: $($test1.Status) | Code: $($test1.StatusCode)" -ForegroundColor $(if($test1.Status -eq "PASS"){"Green"}else{"Red"})

# Test 2: Get Product by ID
Write-Host "`n[TEST 2] Get Product by ID" -ForegroundColor Magenta
$test2 = Test-Endpoint -Name "Get Product by ID" -Method "GET" -URL "$BaseURL/products?id=1"
Write-Host "Status: $($test2.Status) | Code: $($test2.StatusCode)" -ForegroundColor $(if($test2.Status -eq "PASS"){"Green"}else{"Red"})

# Test 3: Get Products by Category
Write-Host "`n[TEST 3] Get Products by Category" -ForegroundColor Magenta
$test3 = Test-Endpoint -Name "Get by Category" -Method "GET" -URL "$BaseURL/products?category=Electronics"
Write-Host "Status: $($test3.Status) | Code: $($test3.StatusCode)" -ForegroundColor $(if($test3.Status -eq "PASS"){"Green"}else{"Red"})

# Test 4: Create Product
Write-Host "`n[TEST 4] Create Product" -ForegroundColor Magenta
$createProductBody = @{
    productName = "Test Product $(Get-Random)"
    description = "Auto-generated test product"
    price = 99.99
    stock = 100
    category = "Test"
    imageUrl = "test.jpg"
} | ConvertTo-Json

$test4 = Test-Endpoint -Name "Create Product" -Method "POST" -URL "$BaseURL/products" -Headers $headers -Body $createProductBody
Write-Host "Status: $($test4.Status) | Code: $($test4.StatusCode)" -ForegroundColor $(if($test4.Status -eq "PASS"){"Green"}else{"Red"})

# Test 5: Create Order
Write-Host "`n[TEST 5] Create Order" -ForegroundColor Magenta
$createOrderBody = @{
    userId = 1
    productId = 1
    quantity = 2
} | ConvertTo-Json

$test5 = Test-Endpoint -Name "Create Order" -Method "POST" -URL "$BaseURL/orders" -Headers $headers -Body $createOrderBody
Write-Host "Status: $($test5.Status) | Code: $($test5.StatusCode)" -ForegroundColor $(if($test5.Status -eq "PASS"){"Green"}else{"Red"})

# Test 6: Get All Orders
Write-Host "`n[TEST 6] Get All Orders" -ForegroundColor Magenta
$test6 = Test-Endpoint -Name "Get All Orders" -Method "GET" -URL "$BaseURL/orders"
Write-Host "Status: $($test6.Status) | Code: $($test6.StatusCode)" -ForegroundColor $(if($test6.Status -eq "PASS"){"Green"}else{"Red"})

# Test 7: Get Orders by User
Write-Host "`n[TEST 7] Get Orders by User" -ForegroundColor Magenta
$test7 = Test-Endpoint -Name "Get Orders by User" -Method "GET" -URL "$BaseURL/orders?userId=1"
Write-Host "Status: $($test7.Status) | Code: $($test7.StatusCode)" -ForegroundColor $(if($test7.Status -eq "PASS"){"Green"}else{"Red"})

# Test 8: Get Order by ID
Write-Host "`n[TEST 8] Get Order by ID" -ForegroundColor Magenta
$test8 = Test-Endpoint -Name "Get Order by ID" -Method "GET" -URL "$BaseURL/orders?id=1"
Write-Host "Status: $($test8.Status) | Code: $($test8.StatusCode)" -ForegroundColor $(if($test8.Status -eq "PASS"){"Green"}else{"Red"})

# Test 9: Update Product
Write-Host "`n[TEST 9] Update Product" -ForegroundColor Magenta
$updateProductBody = @{
    productId = 1
    productName = "Updated Product"
    description = "Updated description"
    price = 149.99
    stock = 75
    category = "Updated"
    imageUrl = "updated.jpg"
} | ConvertTo-Json

$test9 = Test-Endpoint -Name "Update Product" -Method "PUT" -URL "$BaseURL/products" -Headers $headers -Body $updateProductBody
Write-Host "Status: $($test9.Status) | Code: $($test9.StatusCode)" -ForegroundColor $(if($test9.Status -eq "PASS"){"Green"}else{"Red"})

# Test 10: Delete Product
Write-Host "`n[TEST 10] Delete Product" -ForegroundColor Magenta
$test10 = Test-Endpoint -Name "Delete Product" -Method "DELETE" -URL "$BaseURL/products?id=999"
Write-Host "Status: $($test10.Status) | Code: $($test10.StatusCode)" -ForegroundColor $(if($test10.Status -eq "PASS"){"Green"}else{"Red"})

# Summary
Write-Host "`n================================" -ForegroundColor Cyan
Write-Host "Test Summary" -ForegroundColor Cyan
Write-Host "================================" -ForegroundColor Cyan

$passed = ($Results | Where-Object { $_.Status -eq "PASS" }).Count
$failed = ($Results | Where-Object { $_.Status -eq "FAIL" }).Count
$total = $Results.Count

Write-Host "Total Tests: $total" -ForegroundColor Yellow
Write-Host "Passed: $passed" -ForegroundColor Green
Write-Host "Failed: $failed" -ForegroundColor Red

if ($failed -eq 0) {
    Write-Host "`n✓ ALL TESTS PASSED!" -ForegroundColor Green
} else {
    Write-Host "`n✗ Some tests failed. Check results above." -ForegroundColor Red
}

# Display failed test details
if ($failed -gt 0) {
    Write-Host "`nFailed Tests Details:" -ForegroundColor Red
    $Results | Where-Object { $_.Status -eq "FAIL" } | Format-Table -AutoSize
}
