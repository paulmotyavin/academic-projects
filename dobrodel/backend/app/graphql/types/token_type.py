from datetime import datetime

import strawberry


@strawberry.type
class TokenResponse:
    token: str
    expires_at: datetime
