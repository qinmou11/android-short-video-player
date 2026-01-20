package com.example.mediatest.ui.page0;
import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;
import androidx.viewpager2.widget.ViewPager2;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import com.example.mediatest.R;
import com.example.mediatest.ui.page0.adapter.PhotoPagerAdapter;
import com.example.mediatest.network.response.PexelsResponse.PhotoResult;
import java.util.List;
public class PhotoDialogFragment extends DialogFragment {
    private List<PhotoResult> photoResultList;
    private int initialPosition;
    /**
     * 构造函数，传入照片数据和初始位置
     * @param photoResultList 照片数据列表
     * @param initialPosition 初始显示的图片索引
     */
    public PhotoDialogFragment(List<PhotoResult> photoResultList, int initialPosition) {
        this.photoResultList = photoResultList;
        this.initialPosition = initialPosition;
    }
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_photo_dialog, container, false);
        ViewPager2 viewPager = view.findViewById(R.id.viewPager);
        PhotoPagerAdapter adapter = new PhotoPagerAdapter(photoResultList);
        viewPager.setAdapter(adapter);
        viewPager.setCurrentItem(initialPosition);
        return view;
    }
}
