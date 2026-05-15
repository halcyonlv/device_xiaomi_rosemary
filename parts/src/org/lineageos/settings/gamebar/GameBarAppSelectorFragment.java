/*
 * Copyright (C) 2025 kenway214
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package org.lineageos.settings.gamebar;

import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.os.Bundle;
import androidx.preference.PreferenceManager;
import androidx.preference.PreferenceScreen;
import androidx.preference.SwitchPreferenceCompat;

import com.android.settingslib.widget.SettingsBasePreferenceFragment;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class GameBarAppSelectorFragment extends SettingsBasePreferenceFragment {

    public static final String PREF_AUTO_APPS = "game_bar_auto_apps";

    @Override
    public void onCreatePreferences(Bundle savedInstanceState, String rootKey) {
        PreferenceScreen screen = getPreferenceManager().createPreferenceScreen(requireContext());
        setPreferenceScreen(screen);
        PackageManager packageManager = requireContext().getPackageManager();
        List<ApplicationInfo> installedApps = new ArrayList<>(
                packageManager.getInstalledApplications(PackageManager.GET_META_DATA));
        installedApps.removeIf(app -> (app.flags & ApplicationInfo.FLAG_SYSTEM) != 0
                || app.packageName.equals(requireContext().getPackageName()));
        Set<String> autoApps = getSavedAutoApps();
        installedApps.sort((first, second) -> {
            int enabledOrder = Boolean.compare(autoApps.contains(second.packageName),
                    autoApps.contains(first.packageName));
            if (enabledOrder != 0) {
                return enabledOrder;
            }
            return first.loadLabel(packageManager).toString()
                    .compareToIgnoreCase(second.loadLabel(packageManager).toString());
        });
        for (ApplicationInfo appInfo : installedApps) {
            SwitchPreferenceCompat pref = new SwitchPreferenceCompat(requireContext());
            pref.setTitle(appInfo.loadLabel(packageManager));
            pref.setSummary(appInfo.packageName);
            pref.setIcon(appInfo.loadIcon(packageManager));
            pref.setPersistent(false);
            pref.setChecked(autoApps.contains(appInfo.packageName));
            pref.setOnPreferenceChangeListener((preference, value) -> {
                updateAutoApp(appInfo.packageName, (boolean) value);
                return true;
            });
            screen.addPreference(pref);
        }
    }

    private Set<String> getSavedAutoApps() {
        return PreferenceManager.getDefaultSharedPreferences(getContext())
                .getStringSet(PREF_AUTO_APPS, new HashSet<>());
    }

    private void updateAutoApp(String packageName, boolean enabled) {
        Set<String> autoApps = new HashSet<>(getSavedAutoApps());
        if (enabled) {
            autoApps.add(packageName);
        } else {
            autoApps.remove(packageName);
        }
        PreferenceManager.getDefaultSharedPreferences(getContext())
                .edit().putStringSet(PREF_AUTO_APPS, autoApps).apply();
    }
}
