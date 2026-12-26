package com.example.data.input

import android.content.Context
import android.hardware.input.InputManager
import android.view.InputDevice
import com.example.data.model.ConnectedInputDevices
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Monitors real connected hardware gamepads, physical keyboards, and mice via InputManager.
 */
class ControllerMonitor(context: Context) {
    private val inputManager = context.getSystemService(Context.INPUT_SERVICE) as? InputManager

    private val _connectedDevices = MutableStateFlow(readDevices())
    val connectedDevices: StateFlow<ConnectedInputDevices> = _connectedDevices.asStateFlow()

    private val listener = object : InputManager.InputDeviceListener {
        override fun onInputDeviceAdded(deviceId: Int) = refresh()
        override fun onInputDeviceRemoved(deviceId: Int) = refresh()
        override fun onInputDeviceChanged(deviceId: Int) = refresh()
    }

    fun start() {
        inputManager?.registerInputDeviceListener(listener, null)
        refresh()
    }

    fun stop() {
        inputManager?.unregisterInputDeviceListener(listener)
    }

    fun refresh() {
        _connectedDevices.value = readDevices()
    }

    private fun readDevices(): ConnectedInputDevices {
        val gamepads = mutableListOf<String>()
        val keyboards = mutableListOf<String>()
        val mice = mutableListOf<String>()

        for (id in InputDevice.getDeviceIds()) {
            val device = InputDevice.getDevice(id) ?: continue
            if (device.isVirtual) continue
            val sources = device.sources
            val isGamepad = (sources and InputDevice.SOURCE_GAMEPAD) == InputDevice.SOURCE_GAMEPAD ||
                (sources and InputDevice.SOURCE_JOYSTICK) == InputDevice.SOURCE_JOYSTICK
            val isMouse = (sources and InputDevice.SOURCE_MOUSE) == InputDevice.SOURCE_MOUSE
            val isKeyboard = (sources and InputDevice.SOURCE_KEYBOARD) == InputDevice.SOURCE_KEYBOARD &&
                device.keyboardType == InputDevice.KEYBOARD_TYPE_ALPHABETIC

            if (isGamepad) gamepads.add(device.name)
            if (isKeyboard) keyboards.add(device.name)
            if (isMouse) mice.add(device.name)
        }

        return ConnectedInputDevices(
            gamepadNames = gamepads.distinct(),
            keyboardNames = keyboards.distinct(),
            mouseNames = mice.distinct()
        )
    }
}
