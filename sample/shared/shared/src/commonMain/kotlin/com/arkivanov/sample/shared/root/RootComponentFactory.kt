package com.arkivanov.sample.shared.root

import com.arkivanov.sample.shared.cards.DefaultCardsComponent
import com.arkivanov.sample.shared.cards.card.DefaultCardComponent
import com.arkivanov.sample.shared.counters.DefaultCountersComponent
import com.arkivanov.sample.shared.counters.counter.DefaultCounterComponent
import com.arkivanov.sample.shared.customnavigation.DefaultCustomNavigationComponent
import com.arkivanov.sample.shared.customnavigation.DefaultKittenComponent
import com.arkivanov.sample.shared.dialog.DefaultDialogComponent
import com.arkivanov.sample.shared.dynamicfeatures.DefaultDynamicFeaturesComponent
import com.arkivanov.sample.shared.dynamicfeatures.dynamicfeature.DefaultDynamicFeatureComponent
import com.arkivanov.sample.shared.dynamicfeatures.dynamicfeature.FeatureInstaller
import com.arkivanov.sample.shared.menu.DefaultMenuComponent
import com.arkivanov.sample.shared.multipane.DefaultMultiPaneComponent
import com.arkivanov.sample.shared.multipane.author.DefaultArticleAuthorComponent
import com.arkivanov.sample.shared.multipane.database.DefaultArticleDatabase
import com.arkivanov.sample.shared.multipane.details.DefaultArticleDetailsComponent
import com.arkivanov.sample.shared.multipane.list.DefaultArticleListComponent
import com.arkivanov.sample.shared.pages.DefaultPagesComponent
import com.arkivanov.sample.shared.sharedtransitions.DefaultSharedTransitionsComponent
import com.arkivanov.sample.shared.sharedtransitions.gallery.DefaultGalleryComponent
import com.arkivanov.sample.shared.sharedtransitions.photo.DefaultPhotoComponent
import com.arkivanov.sample.shared.sharedtransitions.thumbnail.DefaultThumbnailComponent
import com.arkivanov.sample.shared.tabs.DefaultTabsComponent
import com.badoo.reaktive.scheduler.mainScheduler

fun rootComponentFactory(featureInstaller: FeatureInstaller): RootComponent.Factory {
    val articleDatabase = DefaultArticleDatabase()

    val menuComponentFactory = DefaultMenuComponent.Factory()

    val counterComponentFactory =
        DefaultCounterComponent.Factory(
            mainScheduler = mainScheduler,
            dialogComponentFactory = DefaultDialogComponent.Factory(),
        )

    val countersComponentFactory =
        DefaultCountersComponent.Factory(
            counterComponentFactory = counterComponentFactory,
        )

    val cardComponentFactory =
        DefaultCardComponent.Factory(
            mainScheduler = mainScheduler,
        )

    val cardsComponentFactory =
        DefaultCardsComponent.Factory(
            cardComponentFactory = cardComponentFactory,
        )

    val articleListComponentFactory =
        DefaultArticleListComponent.Factory(
            database = articleDatabase,
        )

    val articleDetailsComponentFactory =
        DefaultArticleDetailsComponent.Factory(
            database = articleDatabase,
        )

    val articleAuthorComponentFactory =
        DefaultArticleAuthorComponent.Factory(
            database = articleDatabase,
        )

    val multiPaneComponentFactory =
        DefaultMultiPaneComponent.Factory(
            articleListComponentFactory = articleListComponentFactory,
            articleDetailsComponentFactory = articleDetailsComponentFactory,
            articleAuthorComponentFactory = articleAuthorComponentFactory,
        )

    val tabsComponentFactory =
        DefaultTabsComponent.Factory(
            menuComponentFactory = menuComponentFactory,
            countersComponentFactory = countersComponentFactory,
            cardsComponentFactory = cardsComponentFactory,
            multiPaneComponentFactory = multiPaneComponentFactory,
        )

    val dynamicFeatureComponentFactory =
        DefaultDynamicFeatureComponent.Factory(
            featureInstaller = featureInstaller,
        )

    val dynamicFeaturesComponentFactory =
        DefaultDynamicFeaturesComponent.Factory(
            dynamicFeatureComponentFactory = dynamicFeatureComponentFactory,
        )

    val kittenComponentFactory = DefaultKittenComponent.Factory(
        mainScheduler = mainScheduler,
    )

    val customNavigationComponentFactory =
        DefaultCustomNavigationComponent.Factory(
            kittenComponentFactory = kittenComponentFactory,
        )

    val pagesComponentFactory = DefaultPagesComponent.Factory(
        kittenComponentFactory = kittenComponentFactory,
    )

    val galleryComponentFactory =
        DefaultGalleryComponent.Factory(
            thumbnailComponentFactory = DefaultThumbnailComponent.Factory(),
        )

    val photoComponentFactory = DefaultPhotoComponent.Factory()

    val sharedTransitionsComponentFactory =
        DefaultSharedTransitionsComponent.Factory(
            galleryComponentFactory = galleryComponentFactory,
            photoComponentFactory = photoComponentFactory,
        )

    return DefaultRootComponent.Factory(
        tabsComponentFactory = tabsComponentFactory,
        dynamicFeaturesComponentFactory = dynamicFeaturesComponentFactory,
        customNavigationComponentFactory = customNavigationComponentFactory,
        pagesComponentFactory = pagesComponentFactory,
        sharedTransitionsComponentFactory = sharedTransitionsComponentFactory,
    )
}
