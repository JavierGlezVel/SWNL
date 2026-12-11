package com.app.swnl.profile

import com.app.swnl.data.profile.*
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.*
import kotlin.test.*

@OptIn(ExperimentalCoroutinesApi::class)
class ProfilePhotoTest {
    private class Store : ProfilePhotoStore {
        var bytes: ByteArray? = null
        var fail = false
        override fun read(): ByteArray? { check(!fail); return bytes }
        override fun write(bytes: ByteArray) { check(!fail); this.bytes = bytes }
        override fun delete() { check(!fail); bytes = null }
    }

    @Test fun filenamesSeparateAccountsAndRejectPaths() {
        val a = profilePhotoFileName("AAAAAAAA-1111-2222-3333-444444444444")
        assertEquals(a, profilePhotoFileName("aaaaaaaa-1111-2222-3333-444444444444"))
        assertNotEquals(a, profilePhotoFileName("bbbbbbbb-1111-2222-3333-444444444444"))
        assertFailsWith<IllegalArgumentException> { profilePhotoFileName("../another-user") }
        assertFailsWith<IllegalArgumentException> { profilePhotoFileName("") }
    }

    @Test fun saveReloadCancelAndRemove() = runTest {
        val store = Store()
        val dispatcher = StandardTestDispatcher(testScheduler)
        val model = ProfilePhotoModel(store, backgroundScope, dispatcher) { require(it.first() == 1.toByte()) }
        model.load(); runCurrent()
        assertFalse(model.state.value.busy)
        assertNull(model.state.value.bytes)
        assertTrue(model.beginSelection())
        assertFalse(model.beginSelection())
        model.selected(Result.success(byteArrayOf(1, 2))); runCurrent()
        assertContentEquals(byteArrayOf(1, 2), store.bytes)
        val reloaded = ProfilePhotoModel(store, backgroundScope, dispatcher) {}
        reloaded.load(); runCurrent()
        assertContentEquals(store.bytes, reloaded.state.value.bytes)
        model.beginSelection()
        model.selected(Result.success(null))
        assertContentEquals(byteArrayOf(1, 2), model.state.value.bytes)
        assertFalse(model.state.value.busy)
        model.remove(); runCurrent()
        assertNull(store.bytes)
        assertNull(model.state.value.bytes)
    }

    @Test fun failedOrInvalidReplacementKeepsPreviousPhoto() = runTest {
        val store = Store().apply { bytes = byteArrayOf(1) }
        val model = ProfilePhotoModel(store, backgroundScope, StandardTestDispatcher(testScheduler)) { require(it.first() == 1.toByte()) }
        model.load(); runCurrent()
        model.beginSelection()
        model.selected(Result.success(byteArrayOf(2))); runCurrent()
        assertContentEquals(byteArrayOf(1), store.bytes)
        assertContentEquals(store.bytes, model.state.value.bytes)
        assertNotNull(model.state.value.error)
        store.fail = true
        model.beginSelection()
        model.selected(Result.success(byteArrayOf(1, 3))); runCurrent()
        assertContentEquals(byteArrayOf(1), model.state.value.bytes)
        assertNotNull(model.state.value.error)
        model.remove(); runCurrent()
        assertContentEquals(byteArrayOf(1), model.state.value.bytes)
        assertNotNull(model.state.value.error)
        model.beginSelection()
        model.selected(Result.failure(IllegalStateException()))
        assertFalse(model.state.value.busy)
        assertContentEquals(byteArrayOf(1), model.state.value.bytes)
    }

    @Test fun separateStoresAndReadErrorsDoNotLeakPhotos() = runTest {
        val dispatcher = StandardTestDispatcher(testScheduler)
        val a = ProfilePhotoModel(Store().apply { bytes = byteArrayOf(1) }, backgroundScope, dispatcher) {}
        val b = ProfilePhotoModel(Store(), backgroundScope, dispatcher) {}
        val failed = ProfilePhotoModel(Store().apply { fail = true }, backgroundScope, dispatcher) {}
        a.load(); b.load(); failed.load(); runCurrent()
        assertNotNull(a.state.value.bytes)
        assertNull(b.state.value.bytes)
        assertNull(failed.state.value.bytes)
        assertNotNull(failed.state.value.error)
        assertFalse(failed.state.value.busy)
    }
}
