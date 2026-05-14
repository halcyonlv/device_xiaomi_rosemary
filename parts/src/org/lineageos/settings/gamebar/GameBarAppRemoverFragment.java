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
import java.util.Set;

public class GameBarAppRemoverFragment extends SettingsBasePreferenceFragment {

    @Override
    public void onCreatePreferences(Bundle savedInstanceState, String rootKey) {
        PreferenceScreen screen = getPreferenceManager().createPreferenceScreen(requireContext());
        setPreferenceScreen(screen);
        PackageManager packageManager = requireContext().getPackageManager();
        for (String pkg : getSavedAutoApps()) {
            try {
                ApplicationInfo info = packageManager.getApplicationInfo(pkg, 0);
                Preference pref = new Preference(requireContext());
                pref.setTitle(info.loadLabel(packageManager));
                pref.setSummary(pkg);
                pref.setIcon(info.loadIcon(packageManager));
                pref.setPersistent(false);
                pref.setOnPreferenceClickListener(preference -> {
                    removeAppFromAutoList(pkg);
                    Toast.makeText(requireContext(), pref.getTitle() + " removed.",
                            Toast.LENGTH_SHORT).show();
                    screen.removePreference(pref);
                    return true;
                });
                screen.addPreference(pref);
            } catch (PackageManager.NameNotFoundException e) {
                removeAppFromAutoList(pkg);
            }
        }
    }

    private Set<String> getSavedAutoApps() {
        return PreferenceManager.getDefaultSharedPreferences(getContext())
                .getStringSet(GameBarAppSelectorFragment.PREF_AUTO_APPS, new HashSet<>());
    }

    private void removeAppFromAutoList(String packageName) {
        Set<String> autoApps = new HashSet<>(getSavedAutoApps());
        autoApps.remove(packageName);
        PreferenceManager.getDefaultSharedPreferences(getContext())
                .edit().putStringSet(GameBarAppSelectorFragment.PREF_AUTO_APPS, autoApps).apply();
    }
}
