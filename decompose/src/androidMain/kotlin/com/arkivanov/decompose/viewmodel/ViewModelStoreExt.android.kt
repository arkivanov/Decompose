package com.arkivanov.decompose.viewmodel

import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.defaultViewModelCreationExtras
import androidx.lifecycle.viewmodel.CreationExtras

internal actual fun ViewModelStoreOwner.baseViewModelCreationExtras(): CreationExtras =
    CreationExtras {
        defaultViewModelCreationExtras[APPLICATION_KEY]?.also { set(APPLICATION_KEY, it) }
    }
