# Privacy Policy

**Oops! No Internet!** (Android library)

**Effective date:** 3 December 2026

This Privacy Policy explains how the open-source Android library **Oops! No Internet!**
(the "Library") handles data. The Library is developed by **Md. Mahmudul Hasan Shohag**
("ImaginativeShohag", "we", "us") and distributed as:

```
org.imaginativeworld.oopsnointernet:oopsnointernet
```

The Library shows dialogs and a snackbar when the device has no Internet connection. Other
developers include it in their own apps (the "Host App"). This policy covers the Library only. The
Host App's own privacy policy governs how that app handles user data.

## Summary

- We do not receive, collect, store, sell or share any personal or sensitive user data through the Library.
- The Library has no servers, user accounts, advertising, analytics, tracking or crash-reporting code.
- The Library reads the device's connection status and airplane mode setting to decide what to show.
- To confirm that a connection works, the Library uses Android's own network validation. Only when
  Android has not validated the network does it send a request to `https://www.google.com`.

## Data we collect

None. The Library does not send any data to us. It does not access the user's name, email address,
contacts, location, camera, microphone, messages, files, advertising ID or other device
identifiers.

## Data handled on the device

### Connection status

The Library reads whether the device is connected to a network and whether airplane mode is on. It
uses this only in memory, to show or hide its dialogs and snackbar, and passes the result to the
`ConnectionCallback` that the Host App may register. The Library does not store or transmit it.

### Connectivity check

When a network is lost, the Library checks whether another connection works. It first asks Android
whether it has validated the active network, which needs no extra request. If Android has not
validated it but the device still reports a connection, the Library requests `https://www.google.com`
over HTTPS. Host Apps can also run this check themselves with
`NoInternetUtils.hasActiveInternetConnection()`. The request carries no personal data and no data
from the Host App, and its response is used only to decide whether the device is online. As with any
internet request, Google may receive:

- the device's IP address, from which an approximate location may be inferred;
- the time of the request; and
- standard request information. The Library sets the user agent to a fixed value, `Test`.

These requests go directly to Google and do not pass through our servers, and we cannot see them.
[Google's Privacy Policy](https://policies.google.com/privacy) applies to them.

### Settings screens

The buttons in the dialogs and snackbar open the system Wi-Fi, airplane mode or settings screens.
The user makes any changes there. The Library does not change device settings itself.

### Logs

Debug builds of the Library write technical messages to the local Android system log. If the
connectivity check fails, the error may also be written to the log. These messages contain no
personal data, and the Library does not transmit them.

## Permissions

| Permission | Purpose |
| --- | --- |
| `android.permission.INTERNET` | To check that the connection works, as described above. |
| `android.permission.ACCESS_NETWORK_STATE` | To read whether the device is connected to a network. |

Both are normal permissions. The Library does not request any runtime (dangerous) permissions.

## Third-party components

Kotlin, Kotlin Coroutines, AndroidX and Material Components for Android provide standard platform and
interface features. We do not use these components to collect user data.

## Information from Google Play

As the provider of the Library, we may have access to usage statistics and crash reports that Google
makes available through the [Google Play SDK Console](https://play.google.com/sdk-console). Google
collects this information, not the Library, and
[Google's Privacy Policy](https://policies.google.com/privacy) applies. We use it only to
understand adoption of the Library, fix problems and tell developers about critical issues.

## Data sharing and sale

We do not sell user data. We have no user data from the Library to share with anyone.

## Data retention and deletion

We hold no user data collected by the Library, so there is none for us to retain or delete. The
Library does not store data on the device.

For data held by a Host App or by Google, please contact its operator.

## Security

The connectivity check uses HTTPS only. The Library sends no personal data over the network.

## Children's privacy

The Library is not directed at children and does not knowingly collect data from anyone, including
children. Developers of apps for children are responsible for ensuring that their use of the Library
meets the applicable requirements.

## Guidance for developers

You are responsible for your app's privacy policy and Google Play Data safety declaration. When
using the Library:

- The Library itself sends no data to its developer, so it requires no declaration for that purpose.
- The connectivity check sends a request to Google, which may receive the device's IP address.
  Declare this where required.
- Any data you collect through `ConnectionCallback` is collected by your app.

## Changes to this policy

We may update this policy when the Library or applicable requirements change. We will publish the
updated version on this page with a new effective date. Earlier versions are available in the
[repository history](https://github.com/ImaginativeShohag/Oops-No-Internet/commits/master/docs/privacy-policy.md).

## Contact

For privacy questions, open an issue on
[GitHub](https://github.com/ImaginativeShohag/Oops-No-Internet/issues). Issues are public, so
please do not include personal or sensitive information.
