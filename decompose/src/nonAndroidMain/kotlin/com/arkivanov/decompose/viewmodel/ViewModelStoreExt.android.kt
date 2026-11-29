package com.arkivanov.decompose.viewmodel

import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.viewmodel.CreationExtras

internal actual fun ViewModelStoreOwner.baseViewModelCreationExtras(): CreationExtras =
    CreationExtras.Empty
