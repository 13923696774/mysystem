# Test script to verify staff1 login functionality

Write-Host "Testing staff1 login with password staff123..."

# Login request
$loginUrl = "http://localhost:8081/api/auth/login"
$loginBody = @{
    username = "staff1"
    password = "staff123"
}

$loginResponse = Invoke-RestMethod -Uri $loginUrl -Method Post -ContentType "application/json" -Body ($loginBody | ConvertTo-Json)

if ($loginResponse.data.token) {
    Write-Host "Login successful! Token obtained: $($loginResponse.data.token.Substring(0, 20))..."
    
    # Test accessing a protected endpoint with the token
    $coursesUrl = "http://localhost:8081/api/admin/courses"
    $headers = @{
        "Authorization" = "Bearer $($loginResponse.data.token)"
    }
    
    try {
        $coursesResponse = Invoke-RestMethod -Uri $coursesUrl -Method Get -Headers $headers
        Write-Host "Successfully accessed courses endpoint! Found $($coursesResponse.Count) courses."
        Write-Host "Test passed! staff1/staff123 login is working correctly."
    } catch {
        Write-Host "Failed to access protected endpoint: $($_.Exception.Message)"
        Write-Host "Test failed!"
    }
} else {
    Write-Host "Login failed! Response: $($loginResponse | ConvertTo-Json)"
    Write-Host "Test failed!"
}