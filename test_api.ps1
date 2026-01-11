# Test API endpoints
Write-Host "=== Testing API Endpoints ==="

# Login to get token
$loginUrl = 'http://localhost:8081/api/auth/login'
$loginBody = @{username='admin'; password='123456'}

Write-Host "\n1. Login Test:"
try {
    $loginResponse = Invoke-WebRequest -Uri $loginUrl -Method Post -Body ($loginBody | ConvertTo-Json) -ContentType "application/json"
    Write-Host "   Status Code: $($loginResponse.StatusCode)"
    
    if ($loginResponse.StatusCode -eq 200) {
        $loginResult = $loginResponse.Content | ConvertFrom-Json
        $token = $loginResult.data.token
        Write-Host "   Login Success! Token: $($token.Substring(0,20))..."
        
        # Test management endpoints
        $headers = @{Authorization="Bearer $token"}
        
        # Endpoints to test
        $interfaces = @(
            @{name='Courses'; url='http://localhost:8081/api/admin/courses'},
            @{name='Card Types'; url='http://localhost:8081/api/admin/card-types'},
            @{name='Coaches'; url='http://localhost:8081/api/admin/coaches'},
            @{name='Schedules'; url='http://localhost:8081/api/admin/schedules'}
        )
        
        foreach ($iface in $interfaces) {
            Write-Host "\n2. Testing $($iface.name) Endpoint:"
            try {
                $response = Invoke-WebRequest -Uri $iface.url -Method Get -Headers $headers
                Write-Host "   URL: $($iface.url)"
                Write-Host "   Status Code: $($response.StatusCode)"
                
                if ($response.StatusCode -eq 200) {
                    $data = $response.Content | ConvertFrom-Json
                    if ($data.records) {
                        Write-Host "   Record Count: $($data.records.Count)"
                    }
                    Write-Host "   ✅ $($iface.name) Endpoint Working"
                } else {
                    Write-Host "   ❌ Request Failed: $($response.Content)"
                }
            } catch {
                Write-Host "   ❌ Request Exception: $_"
            }
        }
    } else {
        Write-Host "   Login Failed: $($loginResponse.Content)"
    }
} catch {
    Write-Host "   Login Request Failed: $_"
}

Write-Host "\n=== Testing Complete ==="