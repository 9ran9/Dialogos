package com.example.dialogos.ui.character

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.dialogos.logic.model.AICharacter
import com.example.dialogos.tool.Event




class CharacterCreationViewModel: ViewModel() {

    private val TAG = "CharacterCreationViewModel"



    private val _characterName = MutableLiveData<String?>()
    val characterName: LiveData<String?> get() = _characterName
    var characterNameData: String?
        get() = _characterName.value
        set(value) {
            _characterName.value = value
        }

    private val _characterDescription = MutableLiveData<String?>()
    val characterDescription: LiveData<String?> get() = _characterDescription
    var characterDescriptionData: String?
        get() = _characterDescription.value
        set(value) {
            _characterDescription.value = value
        }

    private val _systemPrompt = MutableLiveData<String?>()
    val systemPrompt: LiveData<String?> get() = _systemPrompt
    var systemPromptData: String?
        get() = _systemPrompt.value
        set(value) {
            _systemPrompt.value = value
        }


    //验证状态
    val isFormValid: LiveData<Boolean> get() = _isFormValid
    private val _isFormValid = MediatorLiveData<Boolean>().apply {
        value = false
        //主动监听相关字段变化，免得遗漏
        addSource(_characterName) { validateForm() }
        addSource(_characterDescription) { validateForm() }
        addSource(_systemPrompt) { validateForm() }
    }

    //导航事件
    private val _navigateBackWithResult = MutableLiveData<Event<AICharacter?>>()
    val navigateBackWithResult: LiveData<Event<AICharacter?>> get() = _navigateBackWithResult

    //修改已有人物
    var editingCharacter: AICharacter? = null
        private set


    fun setEditingCharacter(character: AICharacter?) {
        editingCharacter = character
        character?.let {
            _characterName.value = it.name
            _characterDescription.value = it.description
            _systemPrompt.value = it.systemPrompt
        }
    }

    private fun validateForm() {
        val nameValid = !_characterName.value.isNullOrBlank()
        val descriptionValid = !_characterDescription.value.isNullOrBlank()
        val promptValid = !_systemPrompt.value.isNullOrBlank()

        _isFormValid.value = nameValid && descriptionValid && promptValid
        Log.d(TAG, "validateForm:${_isFormValid.value}, $nameValid, $descriptionValid, $promptValid ")
    }

    fun saveCharacter() {
        if (_isFormValid.value == false) return

        val character = AICharacter(
            id = editingCharacter?.id ?: generateId(),
            name = _characterName.value!!,
            description = _characterDescription.value!!,
            systemPrompt = _systemPrompt.value!!
        )

        // Use Event wrapper to prevent multiple triggers
        _navigateBackWithResult.value = Event(character)
    }

    fun cancelCreation() {
        _navigateBackWithResult.value = Event(null)
    }

    private fun generateId(): String = System.currentTimeMillis().toString()
}
