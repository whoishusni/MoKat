package id.husni.mokat.actor

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import id.husni.mokat.core.domain.model.ActorDetail
import id.husni.mokat.core.domain.usecase.MoviesUseCase
import id.husni.mokat.core.source.Resources
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ActorViewModel(private val moviesUseCase: MoviesUseCase) : ViewModel() {

    private val _actorDetail = MutableStateFlow<Resources<ActorDetail>>(Resources.Loading())
    val actorDetail: StateFlow<Resources<ActorDetail>> = _actorDetail.asStateFlow()

    private var loadedPersonId: Int? = null

    fun loadActor(personId: Int) {
        if (loadedPersonId == personId) return
        loadedPersonId = personId
        viewModelScope.launch {
            moviesUseCase.getActorDetail(personId).collect { result ->
                _actorDetail.value = result
            }
        }
    }
}
