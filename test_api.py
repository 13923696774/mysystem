import requests
import json

def test_api():
    print("=== 测试管理系统API接口 ===")
    
    # 1. 登录获取token
    login_url = "http://localhost:8081/api/auth/login"
    login_data = {"username": "admin", "password": "123456"}
    
    print("\n1. 登录测试:")
    try:
        login_response = requests.post(login_url, json=login_data)
        print(f"   状态码: {login_response.status_code}")
        
        if login_response.status_code == 200:
            login_result = login_response.json()
            token = login_result.get("data", {}).get("token")
            role = login_result.get("data", {}).get("role")
            print(f"   登录成功! Token: {token[:20]}...")
            print(f"   角色: {role}")
        else:
            print(f"   登录失败: {login_response.text}")
            return
    except Exception as e:
        print(f"   登录请求失败: {e}")
        return
    
    # 2. 测试各个管理接口
    headers = {"Authorization": f"Bearer {token}"}
    
    # 接口列表
    interfaces = [
        ("课程管理", "http://localhost:8081/api/admin/courses"),
        ("卡类型管理", "http://localhost:8081/api/admin/card-types"),
        ("教练管理", "http://localhost:8081/api/admin/coaches"),
        ("排班管理", "http://localhost:8081/api/admin/schedules")
    ]
    
    for name, url in interfaces:
        print(f"\n2. 测试{name}接口:")
        try:
            response = requests.get(url, headers=headers)
            print(f"   URL: {url}")
            print(f"   状态码: {response.status_code}")
            
            if response.status_code == 200:
                data = response.json()
                print(f"   响应类型: {type(data).__name__}")
                
                # 根据接口类型解析数据
                if isinstance(data, dict):
                    if "records" in data:  # 分页数据
                        count = len(data.get("records", []))
                        total = data.get("total", 0)
                        print(f"   数据条数: {count}/{total}")
                        if count > 0:
                            print(f"   第一条数据: {json.dumps(data['records'][0], ensure_ascii=False)[:50]}...")
                    elif "data" in data:  # 包装数据
                        print(f"   数据: {json.dumps(data['data'], ensure_ascii=False)[:100]}...")
                    else:
                        print(f"   数据: {json.dumps(data, ensure_ascii=False)[:100]}...")
                elif isinstance(data, list):
                    print(f"   数据条数: {len(data)}")
                    if len(data) > 0:
                        print(f"   第一条数据: {json.dumps(data[0], ensure_ascii=False)[:50]}...")
                
                print(f"   ✅ {name}接口正常")
            elif response.status_code == 403:
                print(f"   ❌ 访问被拒绝 - 权限不足")
            else:
                print(f"   ❌ 请求失败: {response.text}")
                
        except Exception as e:
            print(f"   ❌ 请求异常: {e}")
    
    print("\n=== 测试完成 ===")

if __name__ == "__main__":
    test_api()