/*
 * Copyright (C) 2022 The Android Open Source Project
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

package com.android.settings.accessibility;

import android.content.Context;
import android.content.res.Resources;
import android.util.Log;
import android.view.Display;
import android.view.DisplayInfo;

import com.android.settingslib.display.DisplayDensityUtils;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/**
 * Data class for storing the configurations related to the display size.
 */
class DisplaySizeData extends PreviewSizeData<Integer> {
    private static final String TAG = "DisplaySizeData";
    private final DisplayDensityUtils mDensity;

    DisplaySizeData(Context context) {
        super(context);

        DisplayDensityUtils density = null;
        try {
            final Predicate<DisplayInfo> predicate =
                    (DisplayInfo info) -> info.type == Display.TYPE_INTERNAL
                            || info.displayId == Display.DEFAULT_DISPLAY;
            density = new DisplayDensityUtils(getContext(), predicate);
        } catch (Throwable t) {
            Log.w(TAG, "Failed to initialize DisplayDensityUtils, using fallback density", t);
        }
        mDensity = density;

        final int initialIndex = mDensity != null ? mDensity.getCurrentIndexForDefaultDisplay() : -1;
        final int[] rawValues = mDensity != null ? mDensity.getDefaultDisplayDensityValues() : null;
        if (initialIndex < 0 || rawValues == null || rawValues.length == 0) {
            final Resources resources = getContext().getResources();
            final int densityDpi = resources.getDisplayMetrics().densityDpi;
            setDefaultValue(densityDpi);
            setInitialIndex(0);
            setValues(Collections.singletonList(densityDpi));
        } else {
            final List<Integer> values = Arrays.stream(rawValues).boxed()
                    .collect(Collectors.toList());
            final int safeIndex = Math.max(0, Math.min(initialIndex, values.size() - 1));
            setDefaultValue(mDensity.getDefaultDensityForDefaultDisplay());
            setInitialIndex(safeIndex);
            setValues(values);
        }
    }

    @Override
    void commit(int currentProgress) {
        if (mDensity == null) {
            return;
        }
        final List<Integer> values = getValues();
        if (currentProgress < 0 || currentProgress >= values.size()) {
            return;
        }
        final int densityDpi = values.get(currentProgress);
        if (densityDpi == getDefaultValue()) {
            mDensity.clearForcedDisplayDensity();
        } else {
            mDensity.setForcedDisplayDensity(currentProgress);
        }
    }
}
