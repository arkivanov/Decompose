package com.arkivanov.decompose.viewmodel

import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.viewmodel.CreationExtras

internal expect fun ViewModelStoreOwner.baseViewModelCreationExtras(): CreationExtras
