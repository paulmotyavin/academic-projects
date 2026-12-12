package com.example.quasar

import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.RecyclerView

// Класс с настраиваемым коллбеком для свайпа элементов в RecyclerView, чтобы удалить билет
abstract class SwipeToDeleteCallback : ItemTouchHelper.Callback(){
    // метод, указывающий направление свайпа
    override fun getMovementFlags(
        recyclerView: RecyclerView,
        viewHolder: RecyclerView.ViewHolder
    ): Int {
        val swipeFlag = ItemTouchHelper.LEFT
        return makeMovementFlags(0, swipeFlag)
    }
    // Метод передвижения элемента по списку (false - для отключения)
    override fun onMove(
        recyclerView: RecyclerView,
        viewHolder: RecyclerView.ViewHolder,
        target: RecyclerView.ViewHolder
    ): Boolean {
        return false
    }

}