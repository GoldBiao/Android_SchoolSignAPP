package lewis.com.sign.utils;

import android.util.SparseArray;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.IdRes;
import androidx.annotation.LayoutRes;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

/**
 * 纯 AndroidX RecyclerView 通用适配器（替代依赖旧版 Support 库的 BaseRecyclerViewAdapterHelper 2.9.30）
 */
public class SimpleAdapter<T> extends RecyclerView.Adapter<SimpleAdapter.SimpleViewHolder> {

    private final int layoutResId;
    private final List<T> data;
    private final ConVert<T> conVert;
    private OnItemClickListener onItemClickListener;

    public SimpleAdapter(@LayoutRes int layoutResId, @Nullable List<T> data, @NonNull ConVert<T> conVert) {
        this.layoutResId = layoutResId;
        this.data = data != null ? data : new ArrayList<>();
        this.conVert = conVert;
    }

    public void setOnItemClickListener(@Nullable OnItemClickListener listener) {
        this.onItemClickListener = listener;
    }

    @NonNull
    @Override
    public SimpleViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(layoutResId, parent, false);
        return new SimpleViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull SimpleViewHolder holder, int position) {
        T item = data.get(position);
        conVert.convert(holder, item);
        holder.itemView.setOnClickListener(v -> {
            if (onItemClickListener != null) {
                int pos = holder.getBindingAdapterPosition();
                if (pos != RecyclerView.NO_POSITION) {
                    onItemClickListener.onItemClick(v, pos);
                }
            }
        });
    }

    @Override
    public int getItemCount() {
        return data.size();
    }

    public interface ConVert<T> {
        void convert(@NonNull SimpleViewHolder helper, @NonNull T item);
    }

    public interface OnItemClickListener {
        void onItemClick(@NonNull View view, int position);
    }

    public static class SimpleViewHolder extends RecyclerView.ViewHolder {
        private final SparseArray<View> views = new SparseArray<>();

        public SimpleViewHolder(@NonNull View itemView) {
            super(itemView);
        }

        @SuppressWarnings("unchecked")
        public <V extends View> V getView(@IdRes int viewId) {
            View view = views.get(viewId);
            if (view == null) {
                view = itemView.findViewById(viewId);
                views.put(viewId, view);
            }
            return (V) view;
        }

        public SimpleViewHolder setText(@IdRes int viewId, CharSequence value) {
            TextView tv = getView(viewId);
            if (tv != null) {
                tv.setText(value);
            }
            return this;
        }
    }
}
