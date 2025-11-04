package com.example.dialogos.ui.drawer

import android.graphics.Color
import android.os.Bundle
import android.util.Log
import android.view.MenuItem
import android.view.View
import android.widget.EditText
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.GravityCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import androidx.drawerlayout.widget.DrawerLayout
import androidx.navigation.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.dialogos.R
import com.example.dialogos.Utils.KeyboardUtils
import com.example.dialogos.databinding.ActivityMainBinding
import com.example.dialogos.logic.model.SceneTopic
import com.example.dialogos.ui.NavigationCommand
import com.example.dialogos.ui.NavigationViewModel

class MainActivity : AppCompatActivity() {

    private val isDeBug = false
    private lateinit var binding: ActivityMainBinding
    private  lateinit var drawerAdapter : DrawerAdapter
    private val mainViewModel: MainViewModel by viewModels()
    private val navigationViewModel: NavigationViewModel by viewModels()
    private val navController by lazy { findNavController(R.id.nav_host_fragment) }


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        initView()
        setupRecyclerView()
        setupDrawer()
        setupObserver()
        setonClickListeners()
    }

    private fun setupObserver() {
        mainViewModel.sceneTopicsList.observe(this) {
            drawerAdapter.updateScenes(it)
        }
        navigationViewModel.navigationEvent.observe(this) {event ->
            event?.getContentIfNotHandled()?.let {
                handleNavigationCommand(it)
                }
        }
        navigationViewModel.sceneTopic.observe(this) {
            binding.SceneTitleView.text = it.peekContent().content
        }

    }

    //TODO:这里只有两个参数，直接参数管理碎片
    private fun handleNavigationCommand(command: NavigationCommand) {
        when (command) {
            is NavigationCommand.NavigateToDeductive -> {
                //普通导航到A页面
                navController.navigate(R.id.deductiveFragment)
            }
            is NavigationCommand.NavigateToChat -> {
                if (navigationViewModel.isHasChatFragment){
                    navController.currentDestination?.id?.let {
                        if (it != R.id.deductiveFragment){
                            //打个补丁
                            navController.popBackStack()
                        }
                    }
                    //如果有缓存的碎片，直接弹出栈
                    navController.popBackStack()
                }else{
                    navController.navigate(R.id.chatFragment)
                    navigationViewModel.isHasChatFragment = true
                }

            }
            is NavigationCommand.RefreshChat ->{
                //传值就行，不需要额外处理
            }

        }
    }


    private fun setonClickListeners() {
        binding.DrawerButtonView.setOnClickListener {
            binding.drawerLayout.openDrawer(GravityCompat.START)
        }
        binding.createScene.setOnClickListener {
            navigationViewModel.NavigatedToDeductive()
        }
        binding.initRoomDataTv.setOnClickListener {
            mainViewModel.initRoomData()
        }
    }

    private fun setupDrawer() {
        binding.drawerLayout.setDebugEnabled(false)
        binding.drawerLayout.setInterceptMode(FlexibleDragDrawerLayout.InterceptMode.FULL_SCREEN)
        binding.drawerLayout.addDrawerListener(
            object : DrawerLayout.DrawerListener{
                override fun onDrawerSlide(drawerView: View, slideOffset: Float) {
                    if (slideOffset > 0.5f) {
                        KeyboardUtils.hideKeyboard(this@MainActivity)
                    }
                }
                override fun onDrawerOpened(drawerView: View) {

                }
                override fun onDrawerClosed(drawerView: View) {}
                override fun onDrawerStateChanged(newState: Int) {}

            }
        )

    }

    private fun initView() {
        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        //这里是窗口的一个监听
        //可以获得状态栏和软键盘的参数，然后动态调整内容区域的高度
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            //拿到状态栏参数
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            //设置padding，让内容向内缩进，因为全屏渲染，所以需要缩进渲染区域，免得被挡住
            //v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            binding.TopView.layoutParams.height = systemBars.top
            binding.TopView2.layoutParams.height = systemBars.top
            binding.TopView.setBackgroundColor(Color.TRANSPARENT)
            binding.TopView2.setBackgroundColor(Color.TRANSPARENT)

            //软盘参数，动态调整内容区域的高度
            val imeBars = insets.getInsets(WindowInsetsCompat.Type.ime())
            //导航栏参数
            val navigation = insets.getInsets(WindowInsetsCompat.Type.navigationBars())
            v.updatePadding(
                bottom = imeBars.bottom
            )
            if (isDeBug){
                Log.d(TAG, "initView: 状态栏高度：${systemBars.top},软盘高度：${imeBars.bottom}")
            }

            insets
        }

    }

    private fun setupRecyclerView() {
        drawerAdapter = DrawerAdapter(
            onSceneClick = {
                onSceneClick(it)
            },
            onMenuItemClick = { scene, item, ->
                handleMenuItemClick(scene, item)
            }
        )
        binding.RecyclerView.apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            this.adapter = drawerAdapter
        }
        //导入数据：
        drawerAdapter.updateScenes(mainViewModel.sceneTopicsList.value)

    }

    private fun handleMenuItemClick(scene: SceneTopic, item: MenuItem) {
        when (item.itemId) {
            R.id.menu_delete -> {
                showDeleteDialog(scene)
            }
            R.id.menu_rename -> {
                showRenameDialog(scene)
            }
        }
    }

    private fun showRenameDialog(scene: SceneTopic) {
        val builder = AlertDialog.Builder(this)
        val dialogView = layoutInflater.inflate(R.layout.dialog_rename, null)
        val editText = dialogView.findViewById<EditText>(R.id.etThemeName)

        editText.setText(scene.content)
        editText.setSelection(scene.content.length)

        builder.setView(dialogView)
                .setTitle("重命名")
                .setPositiveButton("确定") { _, _ ->
                     val newContent = editText.text.toString()
                     if (newContent.isNotEmpty()) {
                         mainViewModel.updateTheme(scene.copy(content = newContent))
                     }
                }
                .setNegativeButton("取消", null)
                .show()
    }

    private fun showDeleteDialog(scene: SceneTopic) {
        AlertDialog.Builder(this)
               .setTitle("删除主题")
               .setMessage("确定删除主题：${scene.content}？")
               .setPositiveButton("确定") { _, _ ->
                    mainViewModel.deleteTheme(scene)
               }
               .setNegativeButton("取消", null)
               .show()
    }

    private fun onSceneClick(scene: SceneTopic) {
        //关闭侧滑菜单
        binding.drawerLayout.closeDrawers()
        navigationViewModel.NavigatedToChat(scene)
        //关闭键盘
        KeyboardUtils.hideKeyboard(this)
    }

    //处理一下返回键
    override fun onBackPressed() {
        if (binding.drawerLayout.isDrawerOpen(GravityCompat.START)) {
            binding.drawerLayout.closeDrawers()
        } else {
            super.onBackPressed()
        }
    }

    companion object {
        private const val TAG = "MainActivity"
    }

}