from aiogram.fsm.state import State


class ModeratorMenu:
    start = State()
    waiting_ticket_reply = State()