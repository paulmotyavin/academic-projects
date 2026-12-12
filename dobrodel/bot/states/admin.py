from aiogram.fsm.state import State, StatesGroup

class AdminState(StatesGroup):
    start = State()
    waiting_moderator_data = State()
    waiting_name = State()
    waiting_desc = State()
    waiting_image = State()
    waiting_points = State()
    waiting_count = State()
    waiting_count_for_add = State()

