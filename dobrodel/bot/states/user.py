from aiogram.fsm.state import State, StatesGroup


class Menu(StatesGroup):
    start = State()
    about_project = State()
    organizations = State()
    org_projects = State()
    support = State()
    faq = State()
    waiting_support_message = State()
    waiting_ticket_reply = State()
    waiting_location = State()
    search_projects = State()
    current_filter = State()
