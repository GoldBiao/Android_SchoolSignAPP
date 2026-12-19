package lewis.com.sign.ui.frg;

import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.RecyclerView;

import java.util.Arrays;
import java.util.List;

import lewis.com.sign.R;
import lewis.com.sign.base.BaseFragment;
import lewis.com.sign.databinding.FrgHomeBinding;
import lewis.com.sign.ui.act.KechengListAct;
import lewis.com.sign.ui.act.KechengTjAct;
import lewis.com.sign.ui.act.RecordAct;
import lewis.com.sign.ui.act.XuankeAct;

public class HomeFrg extends BaseFragment<FrgHomeBinding> {

    private final List<Integer> bannerImages = Arrays.asList(R.drawable.b1, R.drawable.b2, R.drawable.b3);
    private final Handler bannerHandler = new Handler(Looper.getMainLooper());
    private final Runnable bannerAutoScroll = new Runnable() {
        @Override
        public void run() {
            if (binding != null && !bannerImages.isEmpty()) {
                int next = (binding.bannerPager.getCurrentItem() + 1) % bannerImages.size();
                binding.bannerPager.setCurrentItem(next, true);
                bannerHandler.postDelayed(this, 3000);
            }
        }
    };

    @NonNull
    @Override
    protected FrgHomeBinding inflateBinding(@NonNull LayoutInflater inflater, @Nullable ViewGroup container) {
        return FrgHomeBinding.inflate(inflater, container, false);
    }

    @Override
    protected void initView() {
        binding.header.tvTitle.setText("首页");
        binding.bannerPager.setAdapter(new BannerAdapter(bannerImages));

        binding.llXk.setOnClickListener(v -> jumpAct(XuankeAct.class));
        binding.llFace.setOnClickListener(v -> jumpAct(KechengListAct.class));
        binding.llRecord.setOnClickListener(v -> jumpAct(RecordAct.class));
        binding.llTj.setOnClickListener(v -> jumpAct(KechengTjAct.class));
    }

    @Override
    public void onResume() {
        super.onResume();
        bannerHandler.removeCallbacks(bannerAutoScroll);
        bannerHandler.postDelayed(bannerAutoScroll, 3000);
    }

    @Override
    public void onPause() {
        super.onPause();
        bannerHandler.removeCallbacks(bannerAutoScroll);
    }

    private static class BannerAdapter extends RecyclerView.Adapter<BannerAdapter.BannerHolder> {
        private final List<Integer> images;

        BannerAdapter(List<Integer> images) {
            this.images = images;
        }

        @NonNull
        @Override
        public BannerHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            ImageView iv = new ImageView(parent.getContext());
            iv.setLayoutParams(new ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT));
            iv.setScaleType(ImageView.ScaleType.CENTER_CROP);
            return new BannerHolder(iv);
        }

        @Override
        public void onBindViewHolder(@NonNull BannerHolder holder, int position) {
            holder.imageView.setImageResource(images.get(position));
        }

        @Override
        public int getItemCount() {
            return images.size();
        }

        static class BannerHolder extends RecyclerView.ViewHolder {
            final ImageView imageView;

            BannerHolder(@NonNull ImageView itemView) {
                super(itemView);
                this.imageView = itemView;
            }
        }
    }
}
