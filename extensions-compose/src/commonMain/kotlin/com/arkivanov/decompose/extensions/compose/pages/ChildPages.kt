package com.arkivanov.decompose.extensions.compose.pages

import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerScope
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import com.arkivanov.decompose.Child
import com.arkivanov.decompose.ExperimentalDecomposeApi
import com.arkivanov.decompose.Ref
import com.arkivanov.decompose.router.pages.ChildPages
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.StateFlow

/**
 * Displays a list of pages represented by [ChildPages].
 *
 * @param pages an observable [ChildPages] to be displayed.
 * @param onPageSelected a callback called when the selected page changes, e.g. by swiping the pager.
 * The corresponding [ChildPages][com.arkivanov.decompose.router.pages.ChildPages] navigation model
 * should be updated to reflect the change, usually by calling
 * [PagesNavigator#select][com.arkivanov.decompose.router.pages.select].
 * @param modifier a [Modifier] to be applied to the underlying pager.
 * @param scrollAnimation a [PagesScrollAnimation] to be used for pager scrolling when the
 * selected page changes.
 * @param key a stable and unique key representing the child.
 * @param pageContent a composable function that displays the provided child.
 */
@Composable
fun <C : Any, T : Any> ChildPages(
    pages: StateFlow<ChildPages<C, T>>,
    onPageSelected: (index: Int) -> Unit,
    modifier: Modifier = Modifier,
    scrollAnimation: PagesScrollAnimation = PagesScrollAnimation.Disabled,
    pager: ChildPagesPager = defaultHorizontalPager(),
    key: (Child<C, T>) -> Any = Child<*, *>::key,
    pageContent: @Composable PagerScope.(index: Int, page: T) -> Unit,
) {
    ChildPages(
        pages = pages,
        onPageSelected = onPageSelected,
        modifier = modifier,
        scrollAnimation = scrollAnimation,
        pager = pager,
        key = key,
        pageContent = { index, page, _ -> pageContent(index, page) },
    )
}

/**
 * Displays a list of pages represented by [ChildPages].
 *
 * @param pages an observable [ChildPages] to be displayed.
 * @param onPageSelected a callback called when the selected page changes, e.g. by swiping the pager.
 * The corresponding [ChildPages][com.arkivanov.decompose.router.pages.ChildPages] navigation model
 * should be updated to reflect the change, usually by calling
 * [PagesNavigator#select][com.arkivanov.decompose.router.pages.select].
 * @param modifier a [Modifier] to be applied to the underlying pager.
 * @param scrollAnimation a [PagesScrollAnimation] to be used for pager scrolling when the
 * selected page changes.
 * @param key a stable and unique key representing the child.
 * @param pageContent a composable function that displays the provided child.
 */
@ExperimentalDecomposeApi
@Composable
fun <C : Any, T : Any> ChildPages(
    pages: StateFlow<ChildPages<C, T>>,
    onPageSelected: (index: Int) -> Unit,
    modifier: Modifier = Modifier,
    scrollAnimation: PagesScrollAnimation = PagesScrollAnimation.Disabled,
    pager: ChildPagesPager = defaultHorizontalPager(),
    key: (Child<C, T>) -> Any = Child<*, *>::key,
    pageContent: @Composable PagerScope.(index: Int, page: T, PagerState) -> Unit,
) {
    val state by pages.collectAsState(Dispatchers.Main.immediate)

    ChildPages(
        pages = state,
        onPageSelected = onPageSelected,
        modifier = modifier,
        scrollAnimation = scrollAnimation,
        pager = pager,
        key = key,
        pageContent = pageContent,
    )
}

/**
 * Displays a list of pages represented by [ChildPages].
 *
 * @param pages [ChildPages] to be displayed.
 * @param onPageSelected a callback called when the selected page changes, e.g. by swiping the pager.
 * The corresponding [ChildPages][com.arkivanov.decompose.router.pages.ChildPages] navigation model
 * should be updated to reflect the change, usually by calling
 * [PagesNavigator#select][com.arkivanov.decompose.router.pages.select].
 * @param modifier a [Modifier] to be applied to the underlying pager.
 * @param scrollAnimation a [PagesScrollAnimation] to be used for pager scrolling when the
 * selected page changes.
 * @param key a stable and unique key representing the child.
 * @param pageContent a composable function that displays the provided child.
 */
@Composable
fun <C : Any, T : Any> ChildPages(
    pages: ChildPages<C, T>,
    onPageSelected: (index: Int) -> Unit,
    modifier: Modifier = Modifier,
    scrollAnimation: PagesScrollAnimation = PagesScrollAnimation.Disabled,
    pager: ChildPagesPager = defaultHorizontalPager(),
    key: (Child<C, T>) -> Any = Child<*, *>::key,
    pageContent: @Composable PagerScope.(index: Int, page: T) -> Unit,
) {
    ChildPages(
        pages = pages,
        onPageSelected = onPageSelected,
        modifier = modifier,
        scrollAnimation = scrollAnimation,
        pager = pager,
        key = key,
        pageContent = { index, page, _ -> pageContent(index, page) },
    )
}

/**
 * Displays a list of pages represented by [ChildPages].
 *
 * @param pages [ChildPages] to be displayed.
 * @param onPageSelected a callback called when the selected page changes, e.g. by swiping the pager.
 * The corresponding [ChildPages][com.arkivanov.decompose.router.pages.ChildPages] navigation model
 * should be updated to reflect the change, usually by calling
 * [PagesNavigator#select][com.arkivanov.decompose.router.pages.select].
 * @param modifier a [Modifier] to be applied to the underlying pager.
 * @param scrollAnimation a [PagesScrollAnimation] to be used for pager scrolling when the
 * selected page changes.
 * @param key a stable and unique key representing the child.
 * @param pageContent a composable function that displays the provided child.
 */
@ExperimentalDecomposeApi
@Composable
fun <C : Any, T : Any> ChildPages(
    pages: ChildPages<C, T>,
    onPageSelected: (index: Int) -> Unit,
    modifier: Modifier = Modifier,
    scrollAnimation: PagesScrollAnimation = PagesScrollAnimation.Disabled,
    pager: ChildPagesPager = defaultHorizontalPager(),
    key: (Child<C, T>) -> Any = Child<*, *>::key,
    pageContent: @Composable PagerScope.(index: Int, page: T, PagerState) -> Unit,
) {
    val selectedIndex = pages.selectedIndex.coerceAtLeast(0)
    val pageCountState = rememberUpdatedState(pages.items.size)

    val state =
        remember {
            PagerState(
                currentPage = selectedIndex,
                pageCount = { pageCountState.value },
            )
        }

    LaunchedEffect(selectedIndex) {
        if (!state.isScrollInProgress) {
            when (scrollAnimation) {
                is PagesScrollAnimation.Disabled -> state.scrollToPage(selectedIndex)
                is PagesScrollAnimation.Default -> state.animateScrollToPage(page = selectedIndex)
                is PagesScrollAnimation.Custom -> state.animateScrollToPage(page = selectedIndex, animationSpec = scrollAnimation.spec)
            }
        }
    }

    DisposableEffect(state.currentPage, state.targetPage) {
        if (state.currentPage == state.targetPage) {
            onPageSelected(state.currentPage)
        }

        onDispose {}
    }

    pager(
        modifier,
        state,
        { key(pages.items[it]) },
    ) { pageIndex ->
        val item = pages.items[pageIndex]

        val pageRef = remember(item.key) { Ref(item.instance) }
        if (item.instance != null) {
            pageRef.value = item.instance
        }

        val page = pageRef.value
        if (page != null) {
            pageContent(pageIndex, page, state)
        }
    }
}

fun defaultHorizontalPager(): ChildPagesPager =
    { modifier, state, key, pageContent ->
        HorizontalPager(
            modifier = modifier,
            state = state,
            key = key,
            pageContent = pageContent,
        )
    }

fun defaultVerticalPager(): ChildPagesPager =
    { modifier, state, key, pageContent ->
        VerticalPager(
            modifier = modifier,
            state = state,
            key = key,
            pageContent = pageContent,
        )
    }

typealias ChildPagesPager =
    @Composable (
        Modifier,
        PagerState,
        key: (index: Int) -> Any,
        pageContent: @Composable PagerScope.(index: Int) -> Unit,
    ) -> Unit
