import base64
import json
import time
from nacl.signing import SigningKey
from cryptography.hazmat.primitives import serialization
from cryptography.hazmat.backends import default_backend

def base64url_encode(data: bytes) -> str:
    return base64.urlsafe_b64encode(data).rstrip(b'=').decode('utf-8')

def generate_jwt(kid, project_id, private_key_bytes):
    # Header
    header = {
        "alg": "EdDSA",
        "kid": "K75DVFV3J5"
    }
    # Payload
    now = int(time.time())
    payload = {
        "sub": "4KDX498E6E",
        "iat": now - 30,  # 当前时间前30秒
        "exp": now + 80000  # 有效期10分钟，可根据需要调整
    }
    # 编码
    header_b64 = base64url_encode(json.dumps(header, separators=(',', ':')).encode())
    payload_b64 = base64url_encode(json.dumps(payload, separators=(',', ':')).encode())
    signing_input = f"{header_b64}.{payload_b64}".encode()

    # 签名
    signing_key = SigningKey(private_key_bytes)
    signature = signing_key.sign(signing_input).signature
    signature_b64 = base64url_encode(signature)

    # 拼接
    jwt_token = f"{header_b64}.{payload_b64}.{signature_b64}"
    return jwt_token

# 示例用法
if __name__ == "__main__":
    kid = "K75DVFV3J5"
    project_id = "Esp32_1602"
    private_key_base64 = "MC4CAQAwBQYDK2VwBCIEICyJg6LdN6IQszO97o/+/1miYG3sQySrrk7adeXfB6KK"
    private_key_der = base64.b64decode(private_key_base64)
    # 解析PKCS#8格式，提取seed
    private_key = serialization.load_der_private_key(
        private_key_der, password=None, backend=default_backend()
    )
    seed = private_key.private_bytes(
        encoding=serialization.Encoding.Raw,
        format=serialization.PrivateFormat.Raw,
        encryption_algorithm=serialization.NoEncryption()
    )
    now = int(time.time())
    token = generate_jwt(kid, project_id, seed)
    print(seed)
    print(now)
    #print(token)