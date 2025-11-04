package com.example.dialogos.ui.chat

import androidx.fragment.app.viewModels
import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.doOnNextLayout
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.dialogos.Utils.KeyboardUtils
import com.example.dialogos.databinding.FragmentChatBinding
import com.example.dialogos.logic.model.Message
import com.example.dialogos.logic.model.MessageType
import com.example.dialogos.ui.NavigationViewModel



class ChatFragment : Fragment() {

    private val debugEnabled = true
    private val TAG = "ChatFragment"

    private val viewModel: ChatViewModel by viewModels()
    private var _binding: FragmentChatBinding? = null
    private val binding get() = _binding!!
    private val navigationViewModel: NavigationViewModel by activityViewModels()

    private lateinit var messagesAdapter: MessagesAdapter
    private var isUserScrolling = false   //是否用户正在滚动

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentChatBinding.inflate(inflater, container, false)
        binding.viewModel = viewModel
        binding.lifecycleOwner = viewLifecycleOwner
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        setupObservers()
        setupClickListeners()
        setupNavigation()
        loadSceneFromArguments()//用的不多了，先不管
    }

    private fun setupNavigation() {

        navigationViewModel.sceneTopic.observe(viewLifecycleOwner) { event ->
            event.getContentIfNotHandled()?.let {
                //事件处理
                viewModel.setSceneTopic(it)
               }
        }

    }

    private fun setupRecyclerView() {
        messagesAdapter = MessagesAdapter()

        binding.rvMessages.apply {
            adapter = messagesAdapter
            layoutManager = LinearLayoutManager(requireContext()).apply {
                stackFromEnd = false  //不能从底部开始堆叠
                //若为ture,他就会执行普通的滚动，然后一直和长文本底部更新冲突。
            }

            //监听滚动状态，处理是否自动滚动到底部
            addOnScrollListener(object : RecyclerView.OnScrollListener() {
                override fun onScrollStateChanged(recyclerView: RecyclerView, newState: Int) {
                    when (newState) {
                        RecyclerView.SCROLL_STATE_DRAGGING -> {
                            // 用户拖动滚动条
                            isUserScrolling = true
                            viewModel.isShowToBottom(true) // 显示"到底部"按钮
                        }
                        RecyclerView.SCROLL_STATE_SETTLING -> {
                            // 停止拖动滚动条
                            isUserScrolling = true
                        }
                        RecyclerView.SCROLL_STATE_IDLE -> {
                            // 滚动条静止，检查是否需要自动滚动到底部
                            val layoutManager = layoutManager as LinearLayoutManager
                            val lastVisiblePosition = layoutManager.findLastVisibleItemPosition()
                            val totalItemCount = layoutManager.itemCount

                            if (lastVisiblePosition >= totalItemCount - 1) {
                                viewModel.isShowToBottom(false)
                                // 延迟重置滚动状态，其实
                                recyclerView.postDelayed({
                                    isUserScrolling = false
                                    if (debugEnabled){
                                        Log.d(TAG, "非用户滚动")
                                    }
                                }, 1000)
                            }

                        }
                    }
                }

                override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                    // 可以在这里添加更多滚动逻辑
                }
            })

        }

    }

    private fun setupObservers() {

        viewModel.messages.observe(viewLifecycleOwner) { messages ->
            messagesAdapter.submitList(messages)
            //加快滚动执行：
            if(!isUserScrolling && messages.isNotEmpty()){
                //确保消息渲染完成后才滚动，但是数据过快的话可能被冲掉
                binding.rvMessages.post {
                    val layoutManager =  (binding.rvMessages.layoutManager as LinearLayoutManager)

                    binding.rvMessages.postDelayed( {
                        val lastChild = layoutManager.findViewByPosition(messages.size - 1)
                        if (lastChild!= null){
                            //在渲染区，但是底部被遮挡，向上滚动出来
                            val scrollNeeded = lastChild.bottom - binding.rvMessages.height
                            if (scrollNeeded > 0) {
                                binding.rvMessages.smoothScrollBy(0, scrollNeeded-1)
                                //不用动画
                                //binding.rvMessages.scrollBy(0, scrollNeeded)
                            }
                        }else{
                            //为null就是item不在渲染区，直接滚动到底部
                            //binding.rvMessages.smoothScrollToPosition(messages.size - 1)
                            (binding.rvMessages.layoutManager as LinearLayoutManager)
                                .scrollToPositionWithOffset(messages.size - 1, 0)
                        }
                        //定为100毫秒，免得滚动的太快了
                    }, 100)

                    if (debugEnabled){
                        Log.d(TAG, "自动滚动到底部")
                    }
                }
            }
        }

        //显示进度条或者禁用发生按钮。
        viewModel.isLoading.observe(viewLifecycleOwner) { isLoading ->
            if (isLoading) {
                binding.btnSend.isEnabled = false
            } else {
                binding.btnSend.isEnabled = true
            }
        }

    }


    private fun setupClickListeners() {
        //滑动到底部按钮
        binding.fabScrollToBottom.setOnClickListener {
            binding.rvMessages.smoothScrollToPosition(messagesAdapter.itemCount - 1)
            viewModel.isShowToBottom(false)
            isUserScrolling = false
        }
        binding.btnSend.setOnClickListener {
            val content = binding.etMessage.text.toString().trim()
            viewModel.sentMessage(content)
            binding.etMessage.text?.clear()
            isUserScrolling = false
            KeyboardUtils.hideKeyboard(requireActivity())
        }

    }

    private fun loadSceneFromArguments() {
        //得到传递过来的场景
        val args = ChatFragmentArgs.fromBundle(requireArguments())
        val scene = args.scene
        if (scene != null) {

        }


    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        private enum class ScrollMode {
            AUTO, MANUAL
        }
    }
}