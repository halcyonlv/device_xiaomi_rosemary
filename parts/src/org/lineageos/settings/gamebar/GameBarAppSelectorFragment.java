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
import android.widget.Toast;

import androidx.preference.Preference;
import androidx.preference.PreferenceManager;
import androidx.preference.PreferenceScreen;

import com.android.settingslib.widget.SettingsBasePreferenceFragment;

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
        List<ApplicationInfo> installedApps =
                packageManager.getInstalledApplications(PackageManager.GET_META_DATA);
        Set<String> autoApps = getSavedAutoApps();
        for (ApplicationInfo appInfo : installedApps) {
            if ((appInfo.flags & ApplicationInfo.FLAG_SYSTEM) == 0 &&
                !appInfo.packageName.equals(requireContext().getPackageName()) &&
                !autoApps.contains(appInfo.packageName)) {
                Preference pref = new Preference(requireContext());
                pref.setTitle(appInfo.loadLabel(packageManager));
                pref.setSummary(appInfo.packageName);
                pref.setIcon(appInfo.loadIcon(packageManager));
                pref.setPersistent(false);
                pref.setOnPreferenceClickListener(preference -> {
                    addAppToAutoList(appInfo.packageName);
                    Toast.makeText(requireContext(), pref.getTitle() + " added.",
                            Toast.LENGTH_SHORT).show();
                    screen.removePreference(pref);
                    return true;
                });
                screen.addPreference(pref);
            }
        }
    }

    private Set<String> getSavedAutoApps() {
        return PreferenceManager.getDefaultSharedPreferences(getContext())
                .getStringSet(PREF_AUTO_APPS, new HashSet<>());
    }

    private void addAppToAutoList(String packageName) {
        Set<String> autoApps = new HashSet<>(getSavedAutoApps());
        autoApps.add(packageName);
        PreferenceManager.getDefaultSharedPreferences(getContext())
                .edit().putStringSet(PREF_AUTO_APPS, autoApps).apply();
    }
}
