package com.example.mediatest.utils;

import android.content.res.Resources;
import com.bumptech.glide.request.RequestOptions;
import com.bumptech.glide.load.resource.bitmap.CenterCrop;
import com.bumptech.glide.load.resource.bitmap.CircleCrop;
import com.bumptech.glide.load.resource.bitmap.RoundedCorners;

public class GlideOptions {

    public static RequestOptions roundedCorners(int radiusDp) {
        return new RequestOptions()
                .transform(new RoundedCorners(dp2px(radiusDp)));
    }

    public static RequestOptions circle() {
        return new RequestOptions()
                .circleCrop();
    }

    public static RequestOptions centerCropLarge() {
        return new RequestOptions()
                .centerCrop();
    }

    private static int dp2px(int dp) {
        return (int) (dp * Resources.getSystem().getDisplayMetrics().density + 0.5f);
    }
}
