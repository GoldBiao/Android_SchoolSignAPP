package lewis.com.sign.ui.act;

import android.Manifest;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.Matrix;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.camera.core.CameraSelector;
import androidx.camera.core.ImageCapture;
import androidx.camera.core.ImageCaptureException;
import androidx.camera.core.ImageProxy;
import androidx.camera.core.Preview;
import androidx.camera.lifecycle.ProcessCameraProvider;
import androidx.core.content.ContextCompat;
import androidx.core.content.IntentCompat;

import com.google.common.util.concurrent.ListenableFuture;
import com.google.gson.Gson;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import lewis.com.sign.base.BaseActivity;
import lewis.com.sign.bean.ComResult;
import lewis.com.sign.bean.FaceResult;
import lewis.com.sign.bean.KechengList;
import lewis.com.sign.databinding.ActSignBinding;
import lewis.com.sign.utils.BitmapUtils;
import lewis.com.sign.utils.Contance;
import lewis.com.sign.utils.HttpHelper;

/**
 * 人脸签到页：已迁移至 CameraX 1.6.2 + 动态相机权限申请，适配 Android 16/17。
 */
public class SignAct extends BaseActivity<ActSignBinding> {

    private KechengList.DataBean bean;
    private ImageCapture imageCapture;
    private ExecutorService cameraExecutor;
    private int lensFacing = CameraSelector.LENS_FACING_BACK;

    private final ActivityResultLauncher<String> cameraPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), isGranted -> {
                if (isGranted) {
                    startCamera();
                } else {
                    toast("需要相机权限才能进行人脸签到");
                    finish();
                }
            });

    @NonNull
    @Override
    protected ActSignBinding inflateBinding(@NonNull LayoutInflater inflater) {
        return ActSignBinding.inflate(inflater);
    }

    @Override
    public void initView() {
        binding.header.tvTitle.setText("人脸签到");
        binding.header.ivBack.setVisibility(View.VISIBLE);
        binding.header.ivBack.setOnClickListener(v -> finish());
        binding.header.tvRight.setText("切换镜头");
        binding.header.tvRight.setOnClickListener(v -> {
            lensFacing = (lensFacing == CameraSelector.LENS_FACING_BACK)
                    ? CameraSelector.LENS_FACING_FRONT
                    : CameraSelector.LENS_FACING_BACK;
            startCamera();
        });

        bean = IntentCompat.getSerializableExtra(getIntent(), "bean", KechengList.DataBean.class);
        cameraExecutor = Executors.newSingleThreadExecutor();

        binding.camera.setOnClickListener(v -> takePhoto());
        checkCameraPermissionAndStart();
    }

    @Override
    public void initData() {
    }

    private void checkCameraPermissionAndStart() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                == PackageManager.PERMISSION_GRANTED) {
            startCamera();
        } else {
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA);
        }
    }

    private void startCamera() {
        ListenableFuture<ProcessCameraProvider> cameraProviderFuture =
                ProcessCameraProvider.getInstance(this);
        cameraProviderFuture.addListener(() -> {
            try {
                ProcessCameraProvider cameraProvider = cameraProviderFuture.get();
                Preview preview = new Preview.Builder().build();
                preview.setSurfaceProvider(binding.previewView.getSurfaceProvider());

                imageCapture = new ImageCapture.Builder()
                        .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
                        .build();

                CameraSelector cameraSelector = new CameraSelector.Builder()
                        .requireLensFacing(lensFacing)
                        .build();

                cameraProvider.unbindAll();
                cameraProvider.bindToLifecycle(this, cameraSelector, preview, imageCapture);
            } catch (Exception e) {
                Log.e(TAG, "CameraX bind failed", e);
                toast("相机启动失败：" + e.getMessage());
            }
        }, ContextCompat.getMainExecutor(this));
    }

    private void takePhoto() {
        if (imageCapture == null) {
            toast("相机尚未就绪，请稍候");
            return;
        }
        binding.camera.setText("正在比对...");
        binding.camera.setEnabled(false);

        imageCapture.takePicture(cameraExecutor, new ImageCapture.OnImageCapturedCallback() {
            @Override
            public void onCaptureSuccess(@NonNull ImageProxy image) {
                try {
                    Bitmap rawBitmap = image.toBitmap();
                    int rotationDegrees = image.getImageInfo().getRotationDegrees();
                    Bitmap processed = prepareFaceBitmap(rawBitmap, rotationDegrees);
                    String base64 = BitmapUtils.bitmapToBase64(processed);
                    if (processed != rawBitmap) {
                        processed.recycle();
                    }
                    rawBitmap.recycle();
                    runOnUiThread(() -> faceCheck(base64));
                } catch (Exception e) {
                    Log.e(TAG, "Image processing failed", e);
                    runOnUiThread(() -> {
                        toast("图像处理失败，请重试");
                        resetCaptureButton();
                    });
                } finally {
                    image.close();
                }
            }

            @Override
            public void onError(@NonNull ImageCaptureException exception) {
                Log.e(TAG, "takePicture failed", exception);
                runOnUiThread(() -> {
                    toast("拍照失败：" + exception.getMessage());
                    resetCaptureButton();
                });
            }
        });
    }

    private Bitmap prepareFaceBitmap(Bitmap source, int rotationDegrees) {
        Bitmap rotated = source;
        if (rotationDegrees != 0) {
            Matrix matrix = new Matrix();
            matrix.postRotate(rotationDegrees);
            rotated = Bitmap.createBitmap(source, 0, 0, source.getWidth(), source.getHeight(), matrix, true);
        }
        int size = Math.min(rotated.getWidth(), rotated.getHeight());
        int x = (rotated.getWidth() - size) / 2;
        int y = (rotated.getHeight() - size) / 2;
        Bitmap square = Bitmap.createBitmap(rotated, x, y, size, size);
        if (rotated != source && rotated != square) {
            rotated.recycle();
        }
        Bitmap scaled = Bitmap.createScaledBitmap(square, 400, 400, true);
        if (square != scaled) {
            square.recycle();
        }
        return scaled;
    }

    private void resetCaptureButton() {
        if (!isFinishing() && !isDestroyed()) {
            binding.camera.setText("开始拍照");
            binding.camera.setEnabled(true);
        }
    }

    private void faceCheck(String imgBase64) {
        if (imgBase64 == null) {
            toast("图片编码失败，请重试");
            resetCaptureButton();
            return;
        }
        Map<String, String> params = new HashMap<>();
        params.put("img", imgBase64);

        HttpHelper.postForm(Contance.getFaceCheckBase64Url(), params, new HttpHelper.StringCallback() {
            @Override
            public void onSuccess(@NonNull String response) {
                if (isFinishing() || isDestroyed()) {
                    return;
                }
                FaceResult result = new Gson().fromJson(response, FaceResult.class);
                if (result != null && result.data != null && result.data.result != null
                        && result.data.result.user_list != null && !result.data.result.user_list.isEmpty()) {
                    FaceResult.DataBean.ResultBean.UserListBean user = result.data.result.user_list.get(0);
                    if (user.getScore() > 70) {
                        toast("签到人：" + user.user_info);
                        addRecord(user.user_id);
                    } else {
                        toast("人脸不匹配，请重新拍照");
                        resetCaptureButton();
                    }
                } else {
                    toast("对不起，未能成功识别");
                    resetCaptureButton();
                }
            }

            @Override
            public void onError(@NonNull Exception e) {
                Log.e(TAG, "faceCheck failed", e);
                toast("人脸识别请求失败，请检查网络");
                resetCaptureButton();
            }
        });
    }

    private void addRecord(String sid) {
        if (bean == null) {
            toast("课程信息异常");
            resetCaptureButton();
            return;
        }
        String now = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.CHINA).format(new Date());
        Map<String, String> params = new HashMap<>();
        params.put("time", now);
        params.put("kid", String.valueOf(bean.id));
        params.put("sid", sid);

        HttpHelper.postForm(Contance.getAddRecordUrl(), params, new HttpHelper.StringCallback() {
            @Override
            public void onSuccess(@NonNull String response) {
                if (isFinishing() || isDestroyed()) {
                    return;
                }
                ComResult result = new Gson().fromJson(response, ComResult.class);
                if (result != null) {
                    toast("签到成功");
                }
                resetCaptureButton();
            }

            @Override
            public void onError(@NonNull Exception e) {
                Log.e(TAG, "addRecord failed", e);
                toast("写入签到记录失败");
                resetCaptureButton();
            }
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (cameraExecutor != null) {
            cameraExecutor.shutdown();
        }
    }
}
