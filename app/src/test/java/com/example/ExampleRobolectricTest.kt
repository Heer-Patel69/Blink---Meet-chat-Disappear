package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.*
import com.example.ui.BlinkViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("BLINK", appName)
  }

  @Test
  fun `generate random identity updates user profile`() = runBlocking {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val db = androidx.room.Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
        .allowMainThreadQueries()
        .build()
    val dao = db.blinkDao()
    val repository = BlinkRepository(dao)
    
    repository.prepopulateDatabaseIfEmpty()
    val initialProfile = dao.getUserProfile().first()
    assertNotNull(initialProfile)
    
    val viewModel = BlinkViewModel(repository)
    
    // Wait for the flow to emit the auto-randomized profile
    val profile = viewModel.userProfile.first { it.name != "Alex Chen" }
    
    assertNotEquals("Alex Chen", profile.name)
    assertNotEquals("@ephemeral_alex", profile.username)
    
    val oldName = profile.name
    viewModel.generateRandomIdentity()
    
    // Wait for the manual roll to emit
    val newProfile = viewModel.userProfile.first { it.name != oldName }
    assertNotEquals(oldName, newProfile.name)
    
    db.close()
  }
}
