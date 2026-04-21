@echo off
REM Shopping Cart Backend API - Windows Batch Test Script

setlocal enabledelayedexpansion

set BASE_URL=http://localhost:8080/shopping-cart/api
set TEST_COUNT=0
set PASS_COUNT=0
set FAIL_COUNT=0

cls
echo ================================
echo Shopping Cart Backend API Tests
echo ================================
echo Base URL: %BASE_URL%
echo.

REM Test 1: Get All Products
echo [TEST 1] Get All Products
call :test_get "%BASE_URL%/products"
if !ERRORLEVEL! equ 0 (
    set /a PASS_COUNT+=1
    echo Status: PASS
) else (
    set /a FAIL_COUNT+=1
    echo Status: FAIL
)
set /a TEST_COUNT+=1
echo.

REM Test 2: Get Product by ID
echo [TEST 2] Get Product by ID
call :test_get "%BASE_URL%/products?id=1"
if !ERRORLEVEL! equ 0 (
    set /a PASS_COUNT+=1
    echo Status: PASS
) else (
    set /a FAIL_COUNT+=1
    echo Status: FAIL
)
set /a TEST_COUNT+=1
echo.

REM Test 3: Get Products by Category
echo [TEST 3] Get Products by Category
call :test_get "%BASE_URL%/products?category=Electronics"
if !ERRORLEVEL! equ 0 (
    set /a PASS_COUNT+=1
    echo Status: PASS
) else (
    set /a FAIL_COUNT+=1
    echo Status: FAIL
)
set /a TEST_COUNT+=1
echo.

REM Test 4: Get All Orders
echo [TEST 4] Get All Orders
call :test_get "%BASE_URL%/orders"
if !ERRORLEVEL! equ 0 (
    set /a PASS_COUNT+=1
    echo Status: PASS
) else (
    set /a FAIL_COUNT+=1
    echo Status: FAIL
)
set /a TEST_COUNT+=1
echo.

REM Test 5: Get Orders by User
echo [TEST 5] Get Orders by User
call :test_get "%BASE_URL%/orders?userId=1"
if !ERRORLEVEL! equ 0 (
    set /a PASS_COUNT+=1
    echo Status: PASS
) else (
    set /a FAIL_COUNT+=1
    echo Status: FAIL
)
set /a TEST_COUNT+=1
echo.

REM Summary
echo ================================
echo Test Summary
echo ================================
echo Total Tests: %TEST_COUNT%
echo Passed: %PASS_COUNT%
echo Failed: %FAIL_COUNT%
echo.

if %FAIL_COUNT% equ 0 (
    echo ^> ALL TESTS PASSED!
    exit /b 0
) else (
    echo ^> Some tests failed.
    exit /b 1
)

:test_get
setlocal enabledelayedexpansion
curl -s -w "HTTP Status: %%{http_code}" -X GET "%~1"
if errorlevel 1 (
    exit /b 1
)
exit /b 0
