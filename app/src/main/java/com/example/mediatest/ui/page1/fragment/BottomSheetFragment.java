package com.example.mediatest.ui.page1.fragment;
import static com.google.zxing.integration.android.IntentIntegrator.REQUEST_CODE;
import android.Manifest;
import android.app.DownloadManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import com.example.mediatest.R;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import java.io.File;
public class BottomSheetFragment extends BottomSheetDialogFragment {
    private String videoUrl;
    private String outputPath;
    private String videoPath;
    private String watermarkPath;
    /**
     * 创建并返回 BottomSheetFragment 实例
     * @param videoUrl 传递的视频 URL
     * @return BottomSheetFragment 实例
     */
    public static BottomSheetFragment newInstance(String videoUrl) {
        BottomSheetFragment fragment = new BottomSheetFragment();
        Bundle args = new Bundle();
        args.putString("video_url", videoUrl);
        fragment.setArguments(args);
        return fragment;
    }
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_bottom_sheet, container, false);
        if (getArguments() != null) {
            videoUrl = getArguments().getString("video_url");
        }
        TextView option1 = view.findViewById(R.id.option1);
        option1.setOnClickListener(v -> {
            saveVideo(videoUrl);
        });
        TextView option2 = view.findViewById(R.id.option2);
        option2.setOnClickListener(v -> {
            if (ContextCompat.checkSelfPermission(getContext(), Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(getActivity(), new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE}, REQUEST_CODE);
            }
            /*  获取视频路径和水印路径
             *  功能还在调试，所以用了一个本地已经有的文件
             */
            videoPath = "/data/data/com.example.mediatest/files/DownloadedVideo_1732102767159.mp4";
            watermarkPath = "/data/data/com.example.mediatest/files/watermark.png";
            outputPath = "/data/data/com.example.mediatest/files/output_" + System.currentTimeMillis() + ".mp4";
            Log.d("VideoPath", "视频路径: " + videoPath);
            Log.d("WatermarkPath", "水印路径: " + watermarkPath);
            Log.d("OutputPath", "输出路径: " + outputPath);
            String ffmpegCommand = String.format(
                    "-i %s -i %s -filter_complex overlay=50:10 -c:v libx264 -crf 16 -preset slow -c:a aac -b:a 192k -loglevel debug %s",
                    videoPath,
                    watermarkPath,
                    outputPath
            );
            Toast.makeText(getContext(), "视频正在处理...", Toast.LENGTH_SHORT).show();
            dismiss();
        });
        TextView option3 = view.findViewById(R.id.option3);
        option3.setOnClickListener(v -> {
            Log.d("VideoPath", "视频路径: " + videoPath);
            Log.d("WatermarkPath", "水印路径: " + watermarkPath);
            Log.d("OutputPath", "输出路径: " + outputPath);
            dismiss();
        });
        return view;
    }
    /**
     * 保存视频到本地
     * @param videoUrl 视频 URL
     */
    private void saveVideo(String videoUrl) {
        Toast.makeText(getContext(), videoUrl + "视频URL已保存", Toast.LENGTH_SHORT).show();
        DownloadManager downloadManager = (DownloadManager) getContext().getSystemService(Context.DOWNLOAD_SERVICE);
        DownloadManager.Request request = new DownloadManager.Request(Uri.parse(videoUrl));
        String fileName = "DownloadedVideo_" + System.currentTimeMillis() + ".mp4";
        request.setDestinationInExternalPublicDir(Environment.DIRECTORY_MOVIES, fileName);
        downloadManager.enqueue(request);
        dismiss();
    }
}
