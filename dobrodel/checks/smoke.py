"""Check the real local API and optionally the Telegram bot's PostgreSQL storage."""

import argparse
import asyncio
import json
import secrets
import sys
from pathlib import Path
from urllib.parse import urlsplit
from urllib.request import Request, urlopen


def query(base_url, document, variables=None):
    request = Request(
        f"{base_url}/graphql",
        data=json.dumps({"query": document, "variables": variables}).encode(),
        headers={"Content-Type": "application/json"},
    )
    with urlopen(request, timeout=15) as response:
        payload = json.load(response)
    if payload.get("errors"):
        raise RuntimeError([error["message"] for error in payload["errors"]])
    return payload["data"]


def check_api(base_url):
    catalog = query(base_url, "{ categories { id name } }")["categories"]
    assert any(item["name"] == "Тестовая категория" for item in catalog)
    projects = query(base_url, "{ projects { title } }")["projects"]
    assert any(item["title"] == "Тестовый волонтёрский проект" for item in projects)
    fields = query(base_url, '{ __type(name: "UserType") { fields { name } } }')
    assert all(field["name"] != "password" for field in fields["__type"]["fields"])
    suffix = secrets.token_hex(5)
    email = f"volunteer-{suffix}@example.test"
    password = secrets.token_urlsafe(16)
    area = secrets.choice((202, 212, 312, 415, 617, 713, 802, 903))
    user = query(base_url, """
        mutation ($input: UserInput!) {
          register(userInput: $input) { id email points }
        }
        """, {"input": {
            "name": "Тест", "surname": "Волонтёр", "email": email,
            "phone": f"+1{area}55501{secrets.randbelow(99):02d}", "birthDate": "01.01.2000",
            "password": password, "role": "ВОЛОНТЕР", "points": 0,
        }})["register"]
    session = query(base_url, """
        mutation ($email: String!, $password: String!) {
          login(login: $email, password: $password) { token }
        }
        """, {"email": email, "password": password})["login"]
    user_id = query(base_url, "query ($token: String!) { me(token: $token) { id } }",
                    {"token": session["token"]})["me"]["id"]
    assert user_id == user["id"]
    ticket = query(base_url, """
        mutation ($userId: BigInt!, $message: String!) {
          createTicket(userId: $userId, message: $message) { id }
        }
        """, {"userId": user_id, "message": "Синтетическое обращение"})["createTicket"]
    assert ticket["id"]
    print("API: catalog, registration, login, profile and support ticket passed")
    return user_id, ticket["id"]


async def check_bot(base_url, user_id, ticket_id):
    sys.path.insert(0, str(Path(__file__).resolve().parents[1] / "bot"))
    from aiogram.fsm.state import State
    from aiogram.fsm.storage.base import StorageKey
    from config import PostgresConfig
    from routers import router
    from services.api_client import APIClient
    from services.PostgresStorage import PostgresStorage

    assert router.sub_routers
    assert PostgresConfig.HOST in {"127.0.0.1", "localhost"}
    storage = PostgresStorage(PostgresConfig.URL)
    id_ = secrets.randbelow(10**9)
    key = StorageKey(bot_id=1, chat_id=id_, user_id=id_)
    state = State("test")
    try:
        await storage.connect()
        await storage.set_state(key, state)
        await storage.set_data(key, {"sample": True})
        assert await storage.get_state(key) == state.state
        assert await storage.get_data(key) == {"sample": True}
        result = await APIClient(base_url).graphql_query(
            "query ($id: BigInt!) { userTickets(userId: $id) { id } }", {"id": user_id}
        )
        assert "errors" not in result, result.get("errors")
        assert any(ticket["id"] == ticket_id for ticket in result["data"]["userTickets"])
    finally:
        await storage.close()
    print("Bot: routers, PostgreSQL FSM and GraphQL client passed")


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--api", default="http://127.0.0.1:8000")
    parser.add_argument("--bot", action="store_true")
    args = parser.parse_args()
    if urlsplit(args.api).hostname not in {"127.0.0.1", "localhost"}:
        parser.error("Use a local API and a disposable database.")
    user_id, ticket_id = check_api(args.api.rstrip("/"))
    if args.bot:
        asyncio.run(check_bot(args.api.rstrip("/"), user_id, ticket_id))
