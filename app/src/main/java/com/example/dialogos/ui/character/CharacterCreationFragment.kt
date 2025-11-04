package com.example.dialogos.ui.character
//包位置引用很重要

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.example.dialogos.databinding.FragmentCharacterCreationBinding


class CharacterCreationFragment : Fragment() {

    private var _binding: FragmentCharacterCreationBinding? = null
    private val binding get() = _binding!!
    private val viewModel: CharacterCreationViewModel by viewModels()

    //导航参数，另一个fragment传入本fragment的更安全的数据传递实列
    private val args: CharacterCreationFragmentArgs by navArgs()
    private val TAG = "CharacterCreationFragment"

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCharacterCreationBinding.inflate(inflater, container, false)
        binding.viewModel = viewModel
        binding.lifecycleOwner = viewLifecycleOwner
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        observeNavigation()
        loadCharacterForEditing()
    }

    //这个的作用就是创建完后，把event传回上一个fragment。
    private fun observeNavigation() {
        //监测创建结果，然后放入导航栈中
        viewModel.navigateBackWithResult.observe(viewLifecycleOwner){ event ->
            event.getContentIfNotHandled()?.let { character ->
                findNavController().previousBackStackEntry?.savedStateHandle?.set(
                    "character_result",character
                )//将character保存到上一个fragment的savedStateHandle中

            }
            //无论保存还是取消，都弹出当前fragment，所以才要Event保护
            findNavController().popBackStack()  //导航回弹到上一个fragment


        }

    }

    //用于在主fragment传入已有AICharacter，然后进行修改。
    private fun loadCharacterForEditing() {
        val characterToEdit = args.characterToEdit
        if (characterToEdit != null) {
            viewModel.setEditingCharacter(characterToEdit)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

}