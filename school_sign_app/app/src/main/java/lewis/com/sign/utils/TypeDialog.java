package lewis.com.sign.utils;

import android.app.Activity;
import android.app.Dialog;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.TextView;

import androidx.annotation.NonNull;

import java.util.List;

import lewis.com.sign.R;

public class TypeDialog extends Dialog implements View.OnClickListener {
    private final View view;
    private final Activity context;
    private onSelectListener listener;

    public TypeDialog(@NonNull Activity context) {
        super(context, R.style.DialogSty);
        this.context = context;
        view = View.inflate(context, R.layout.dialog_type, null);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(view);
        setCancelable(true);
        setCanceledOnTouchOutside(true);
        Window window = this.getWindow();
        if (window != null) {
            window.setGravity(Gravity.BOTTOM);
            WindowManager.LayoutParams params = window.getAttributes();
            params.width = WindowManager.LayoutParams.MATCH_PARENT;
            params.height = (int) (context.getResources().getDisplayMetrics().heightPixels * 0.5);
            window.setAttributes(params);
            window.setWindowAnimations(R.style.dialog_ani);
        }
    }

    public void setContent(String s1, final List<String> list) {
        TextView title = view.findViewById(R.id.title);
        ImageView close = view.findViewById(R.id.close);
        title.setText(s1);
        close.setOnClickListener(this);
        ListView listView = view.findViewById(R.id.listView);
        listView.setAdapter(new DialogSelectAdapter(context, list));
        listView.setOnItemClickListener((parent, itemView, position, id) -> {
            if (listener != null) {
                listener.onSelect(list.get(position));
            }
        });
    }

    @Override
    public void onClick(View v) {
        if (v.getId() == R.id.close) {
            dismiss();
        }
    }

    public void setListener(onSelectListener listener) {
        this.listener = listener;
    }

    public interface onSelectListener {
        void onSelect(String model);
    }
}
