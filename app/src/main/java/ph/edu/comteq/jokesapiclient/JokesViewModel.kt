package ph.edu.comteq.jokesapiclient

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class JokeUiState{
    object Idle: JokeUiState() //Initial state
    object Loading: JokeUiState() //Loading state
    data class Success(val jokes: List<Joke>): JokeUiState() //Success state
    data class Error(val message: String): JokeUiState() //Error state
}


class JokesViewModel: ViewModel() {
    private val api = RetrofitInstance.jokeAPI

    // private: only viewmodel can change
    private val _uiState = MutableStateFlow<JokeUiState>(JokeUiState.Idle)

    // public: can be observed by UI
    val uiState: StateFlow<JokeUiState> = _uiState.asStateFlow()

    // fetch jokes
    fun getJokes(){
        viewModelScope.launch {
            _uiState.value = JokeUiState.Loading
            try {
                val jokes = api.getJokes()
                _uiState.value = JokeUiState.Success(jokes)
            } catch (e: Exception){
                _uiState.value = JokeUiState.Error(e.message ?: "Unknown error")
            }
        }
    }

    fun addJoke(setup: String, punchline: String){
        viewModelScope.launch {
            try{
                val newJoke = Joke(id = null, setup = setup, punchline = punchline)
                api.addJoke(newJoke)
                getJokes()
            } catch (e: Exception){
                _uiState.value = JokeUiState.Error(e.message ?: "Unknown error")
            }
        }
    }
    fun deleteJoke(id:Int){
        viewModelScope.launch {
            try {
                api.deleteJoke(id)
                getJokes()
            } catch (e: Exception){
                _uiState.value = JokeUiState.Error(
                    "Failed to delete joke: ${e.message ?: "Unknown error"}"
                )
            }
        }
    }
    fun updateJoke(id: Int, setup: String, punchline: String){
        viewModelScope.launch {
            try {
                val updatedJoke = Joke(id = id, setup = setup, punchline = punchline)
                api.updateJoke(id, updatedJoke)
                getJokes()
            } catch (e: Exception) {
                _uiState.value = JokeUiState.Error(
                    "Failed to update joke: ${e.message ?: "Unknown error"}"
                )
            }
        }
    }
}

