package com.code.book.ui

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.code.book.ui.theme.BookTheme
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@HiltAndroidTest
@RunWith(AndroidJUnit4::class)
class BookAppTest {
    
    @get:Rule(order = 0)
    val hiltRule = HiltAndroidRule(this)
    
    @get:Rule(order = 1)
    val composeTestRule = createComposeRule()
    
    @Before
    fun setup() {
        hiltRule.inject()
    }
    
    @Test
    fun bookApp_displaysBottomNavigation() {
        composeTestRule.setContent {
            BookTheme {
                BookApp()
            }
        }
        
        // 验证底部导航栏存在
        composeTestRule.onNodeWithText("仪表板").assertIsDisplayed()
        composeTestRule.onNodeWithText("图书").assertIsDisplayed()
        composeTestRule.onNodeWithText("用户").assertIsDisplayed()
        composeTestRule.onNodeWithText("借阅").assertIsDisplayed()
    }
    
    @Test
    fun bookApp_navigationWorks() {
        composeTestRule.setContent {
            BookTheme {
                BookApp()
            }
        }
        
        // 点击图书标签
        composeTestRule.onNodeWithText("图书").performClick()
        
        // 验证导航到图书页面
        composeTestRule.onNodeWithText("图书管理").assertIsDisplayed()
        
        // 点击用户标签
        composeTestRule.onNodeWithText("用户").performClick()
        
        // 验证导航到用户页面
        composeTestRule.onNodeWithText("用户管理").assertIsDisplayed()
        
        // 点击借阅标签
        composeTestRule.onNodeWithText("借阅").performClick()
        
        // 验证导航到借阅页面
        composeTestRule.onNodeWithText("借阅管理").assertIsDisplayed()
    }
    
    @Test
    fun bookApp_dashboardDisplaysCorrectly() {
        composeTestRule.setContent {
            BookTheme {
                BookApp()
            }
        }
        
        // 验证仪表板内容
        composeTestRule.onNodeWithText("图书管理系统").assertIsDisplayed()
        composeTestRule.onNodeWithText("图书统计").assertIsDisplayed()
        composeTestRule.onNodeWithText("用户统计").assertIsDisplayed()
        composeTestRule.onNodeWithText("借阅统计").assertIsDisplayed()
    }
}
