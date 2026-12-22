package bo.tuki.app.feature.categories.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import bo.tuki.app.feature.categories.domain.Category
import bo.tuki.app.feature.categories.domain.CategoryDraft
import bo.tuki.app.feature.categories.domain.CategoryError
import bo.tuki.app.feature.categories.domain.CategoryFailure
import bo.tuki.app.feature.categories.domain.ManageCategories
import bo.tuki.app.feature.movements.domain.MovementType
import kotlinx.coroutines.launch

internal enum class Prompt { DISCARD, DELETE, BLOCKED }

internal class CategoriesViewModel(private val manage: ManageCategories) : ViewModel() {
    var items by mutableStateOf<List<Category>>(emptyList())
        private set
    var type by mutableStateOf(MovementType.EXPENSE)
        private set
    var draft by mutableStateOf<CategoryDraft?>(null)
        private set
    var busy by mutableStateOf(false)
        private set
    var failure by mutableStateOf<CategoryFailure?>(null)
        private set
    var prompt by mutableStateOf<Prompt?>(null)
        private set
    var failedDelete by mutableStateOf(false)
        private set
    private var initial: CategoryDraft? = null

    init {
        reload()
    }

    fun reload() = runRequest { items = manage.list() }

    fun select(value: MovementType) {
        type = value
    }

    fun open(item: Category? = null) {
        initial =
            item?.let { CategoryDraft(it.id, it.name, it.type, it.icon) }
                ?: CategoryDraft(type = type)
        draft = initial
        failure = null
    }

    fun change(value: CategoryDraft) {
        if (busy) return
        draft = value
        failure = null
    }

    fun close() {
        if (busy) return
        if (draft != initial) prompt = Prompt.DISCARD else finish()
    }

    fun askDelete() {
        if (!busy && draft?.id != null) prompt = Prompt.DELETE
    }

    fun dismiss() {
        prompt = null
    }

    fun finish() {
        val refresh = failure?.reason == CategoryError.MISSING
        draft = null
        initial = null
        prompt = null
        failure = null
        if (refresh) reload()
    }

    fun save() {
        val value = draft ?: return
        runRequest {
            val saved = manage.save(value)
            type = saved.type
            items = (items.filterNot { it.id == saved.id } + saved).sortedBy { it.name.lowercase() }
            finish()
        }
    }

    fun delete() {
        val id = draft?.id ?: return
        prompt = null
        runRequest {
            failedDelete = true
            manage.delete(id)
            items = items.filterNot { it.id == id }
            finish()
        }
    }

    private fun runRequest(action: suspend () -> Unit) {
        if (busy) return
        busy = true
        failedDelete = false
        failure = null
        viewModelScope.launch {
            try {
                action()
            } catch (error: CategoryFailure) {
                failure = error
                if (error.reason == CategoryError.IN_USE) prompt = Prompt.BLOCKED
            } finally {
                busy = false
            }
        }
    }
}
