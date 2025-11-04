package com.example.dialogos.ui.deductive

import androidx.fragment.app.viewModels
import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.dialogos.databinding.FragmentDeductiveBinding
import com.example.dialogos.logic.model.AICharacter
import com.example.dialogos.ui.NavigationViewModel

class DeductiveFragment : Fragment() {

    companion object {
        fun newInstance() = DeductiveFragment()
        private const val TAG = "DeductiveFragment"
    }

    private val viewModel: DeductiveViewModel by viewModels()
    private val navigationViewModel: NavigationViewModel by activityViewModels()
    private var _binding: FragmentDeductiveBinding? = null
    private val binding get() = _binding!!
    private lateinit var aiCharacterAdapter: AICharacterAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDeductiveBinding.inflate(inflater, container, false)
        //拿一下viewModel，用以绑定VM,确定lifecycleOwner用以dataBinding动态更新UI
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.viewModel = viewModel
        binding.lifecycleOwner = viewLifecycleOwner

        setupRecyclerView()
        setupObservers()
        setupNavigation()
        setupListeners()

    }

    private fun setupListeners() {


    }


    private fun setupRecyclerView() {
        aiCharacterAdapter = AICharacterAdapter(viewModel)
        binding.layoutReadyState?.rvAiCharacters?.apply {
            adapter = aiCharacterAdapter
            layoutManager = LinearLayoutManager(requireContext())
        }
    }

    private fun setupObservers() {
        //监听AICharacter列表变化
        viewModel.aiCharacters.observe(viewLifecycleOwner){ characters ->
            aiCharacterAdapter.submitList(characters)
        }
        //监听导航,跳转到编辑角色界面
        viewModel.navigateToEditCharacter.observe(viewLifecycleOwner) { event ->
            event.getContentIfNotHandled().let { character ->
                navigateToEditCharacter(character)
            }
        }

    }


    private fun setupNavigation() {

        //导航到聊天界面
        binding.layoutReadyState?.btnStartScene?.setOnClickListener {
            navigateToChat()
        }

        //切换到场景创建界面
        binding.layoutEmptyState?.createSceneBg?.setOnClickListener {
            //直接切换到场景创建界面
            viewModel.startCreate()
        }

        //导航到角色创建界面
        binding.layoutReadyState?.btnAddAi?.setOnClickListener {
            navigateToCreateCharacter()
        }

        //监听导航返回栈,处理返回栈的结果
        findNavController().currentBackStackEntry?.savedStateHandle?.getLiveData<AICharacter?>(
            "character_result")?.observe(viewLifecycleOwner){ result->
            //把实列存入VM中
            result?.let { character ->
                viewModel.addCharacter(character)
            }
            //清掉返回栈实列
            findNavController().currentBackStackEntry?.savedStateHandle?.
            remove<AICharacter>("character_result")
            Log.d(TAG, "setupNavigation: 导航监听的作用")
        }

    }

    private fun navigateToCreateCharacter() {
        val action = DeductiveFragmentDirections.actionMainFragmentToCharacterCreationFragment(
            characterToEdit = null //传入null就是新建，传入character就是修改。
        )
        findNavController().navigate(action) //启动导航活动
    }

    private fun navigateToEditCharacter(character: AICharacter?) {
        val action = DeductiveFragmentDirections.actionMainFragmentToCharacterCreationFragment(
            characterToEdit = character, //传入null就是新建，传入character就是修改。
        )
        findNavController().navigate(action) //启动导航活动
    }

    //碎片切换到聊天fragment,注意返回栈问题。
    private fun navigateToChat() {
        val sceneTopic = viewModel.startNewScene()?: return //获取场景实例
        //导航在activity中统一处理
        navigationViewModel.NavigatedToChat(sceneTopic)
        viewModel.resetToSetup() //重置UI状态
    }

    //在onResume中处理返回栈的结果
    override fun onResume() {
        super.onResume()
        findNavController().currentBackStackEntry?.savedStateHandle?.getLiveData<AICharacter?>(
            "character_result")?.observe(viewLifecycleOwner){ result->
            //把实列存入VM中
            result?.let { character ->
                viewModel.addCharacter(character)
            }
            //清掉返回栈实列
            findNavController().currentBackStackEntry?.savedStateHandle?.
            remove<AICharacter>("character_result")
            Log.d(TAG, "onResume: Resume的作用")

        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

}