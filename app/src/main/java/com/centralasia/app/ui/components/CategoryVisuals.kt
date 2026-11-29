package com.centralasia.app.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Apartment
import androidx.compose.material.icons.outlined.DirectionsCar
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material.icons.outlined.Translate
import androidx.compose.ui.graphics.vector.ImageVector
import com.centralasia.app.data.model.ServiceCategory

/** One outlined icon per business line – keeps the icon system consistent everywhere. */
val ServiceCategory.icon: ImageVector
    get() = when (this) {
        ServiceCategory.TRANSLATION -> Icons.Outlined.Translate
        ServiceCategory.FLEET -> Icons.Outlined.DirectionsCar
        ServiceCategory.PROPERTY -> Icons.Outlined.Apartment
        ServiceCategory.LOCAL -> Icons.Outlined.Storefront
    }
