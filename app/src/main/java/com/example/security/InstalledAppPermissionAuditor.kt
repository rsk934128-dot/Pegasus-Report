package com.example.security

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.os.Build
import com.example.data.AppPermissionAuditItem
import com.example.data.PermissionAuditSummary
import com.example.data.RiskLevel
import com.example.data.SensitivePermissionType

/**
 * Play-policy-compliant auditor inspecting user-visible launcher apps declared via
 * `<queries>` in AndroidManifest.xml (no QUERY_ALL_PACKAGES permission).
 */
object InstalledAppPermissionAuditor {

    fun audit(context: Context): PermissionAuditSummary {
        val pm = context.packageManager
        val mainIntent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }

        val resolvedApps = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pm.queryIntentActivities(mainIntent, PackageManager.ResolveInfoFlags.of(0L))
        } else {
            @Suppress("DEPRECATION")
            pm.queryIntentActivities(mainIntent, 0)
        }

        val uniquePackages = resolvedApps
            .mapNotNull { it.activityInfo?.packageName }
            .filter { it != context.packageName }
            .distinct()

        val items = mutableListOf<AppPermissionAuditItem>()
        var cameraCount = 0
        var micCount = 0
        var locationCount = 0

        for (pkgName in uniquePackages) {
            val pkgInfo = runCatching {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    pm.getPackageInfo(
                        pkgName,
                        PackageManager.PackageInfoFlags.of(PackageManager.GET_PERMISSIONS.toLong()),
                    )
                } else {
                    @Suppress("DEPRECATION")
                    pm.getPackageInfo(pkgName, PackageManager.GET_PERMISSIONS)
                }
            }.getOrNull() ?: continue

            val grantedTypes = extractGrantedSensitivePermissions(pkgInfo)
            if (grantedTypes.isEmpty()) continue

            if (SensitivePermissionType.Camera in grantedTypes) cameraCount++
            if (SensitivePermissionType.Microphone in grantedTypes) micCount++
            if (SensitivePermissionType.Location in grantedTypes) locationCount++

            val appInfo = pkgInfo.applicationInfo
            val appName = if (appInfo != null) {
                runCatching { pm.getApplicationLabel(appInfo).toString() }.getOrDefault(pkgName)
            } else {
                pkgName
            }
            val isSystemApp = appInfo != null &&
                (appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0 &&
                (appInfo.flags and ApplicationInfo.FLAG_UPDATED_SYSTEM_APP) == 0

            val risk = when {
                grantedTypes.size >= 4 ||
                    (SensitivePermissionType.Camera in grantedTypes &&
                        SensitivePermissionType.Microphone in grantedTypes &&
                        SensitivePermissionType.Location in grantedTypes) -> RiskLevel.High
                grantedTypes.size >= 2 -> RiskLevel.Medium
                else -> RiskLevel.Low
            }

            items += AppPermissionAuditItem(
                packageName = pkgName,
                appName = appName,
                isSystemApp = isSystemApp,
                grantedPermissions = grantedTypes,
                riskLevel = risk,
            )
        }

        val sorted = items.sortedWith(
            compareByDescending<AppPermissionAuditItem> { it.grantedPermissions.size }
                .thenBy { it.isSystemApp }
                .thenBy { it.appName.lowercase() }
        )

        return PermissionAuditSummary(
            totalScannedApps = uniquePackages.size,
            appsWithSensitiveAccess = sorted,
            highExposureCount = sorted.count { it.riskLevel == RiskLevel.High },
            cameraCount = cameraCount,
            micCount = micCount,
            locationCount = locationCount,
        )
    }

    private fun extractGrantedSensitivePermissions(pkgInfo: PackageInfo): List<SensitivePermissionType> {
        val requested = pkgInfo.requestedPermissions ?: return emptyList()
        val flags = pkgInfo.requestedPermissionsFlags ?: return emptyList()
        val granted = linkedSetOf<SensitivePermissionType>()

        for (i in requested.indices) {
            if (i >= flags.size) break
            val isGranted = (flags[i] and PackageInfo.REQUESTED_PERMISSION_GRANTED) != 0
            if (!isGranted) continue

            when (requested[i]) {
                Manifest.permission.CAMERA -> granted += SensitivePermissionType.Camera
                Manifest.permission.RECORD_AUDIO -> granted += SensitivePermissionType.Microphone
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION -> granted += SensitivePermissionType.Location
                Manifest.permission.READ_SMS -> granted += SensitivePermissionType.Sms
                Manifest.permission.READ_CONTACTS -> granted += SensitivePermissionType.Contacts
            }
        }

        return granted.toList()
    }
}
