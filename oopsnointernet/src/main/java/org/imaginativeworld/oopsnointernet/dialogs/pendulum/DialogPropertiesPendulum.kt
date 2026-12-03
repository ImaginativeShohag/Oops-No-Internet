/**
 * Copyright © 2020 Md. Mahmudul Hasan Shohag. All rights reserved.
 */

package org.imaginativeworld.oopsnointernet.dialogs.pendulum

import org.imaginativeworld.oopsnointernet.dialogs.base.BaseDialogProperties

class DialogPropertiesPendulum(
    var noInternetConnectionTitle: String = "",
    var noInternetConnectionMessage: String = "",
    var showInternetOnButtons: Boolean = false,
    var pleaseTurnOnText: String = "",
    var wifiOnButtonText: String = "",
    var mobileDataOnButtonText: String = "",
    var onAirplaneModeTitle: String = "",
    var onAirplaneModeMessage: String = "",
    var pleaseTurnOffText: String = "",
    var airplaneModeOffButtonText: String = "",
    var showAirplaneModeOffButtons: Boolean = false,
) : BaseDialogProperties()
