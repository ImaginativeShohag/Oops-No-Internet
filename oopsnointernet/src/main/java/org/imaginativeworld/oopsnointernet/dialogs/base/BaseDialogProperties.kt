/**
 * Copyright © 2020 Md. Mahmudul Hasan Shohag. All rights reserved.
 */

package org.imaginativeworld.oopsnointernet.dialogs.base

import org.imaginativeworld.oopsnointernet.callbacks.ConnectionCallback

abstract class BaseDialogProperties(
    var cancelable: Boolean = false,
    var connectionCallback: ConnectionCallback? = null,
)
