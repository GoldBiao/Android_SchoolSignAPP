package lewis.com.sign.ui.act;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.core.content.IntentCompat;

import com.github.mikephil.charting.components.Legend;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.components.YAxis;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.formatter.ValueFormatter;
import com.github.mikephil.charting.interfaces.datasets.IBarDataSet;

import java.util.ArrayList;
import java.util.List;

import lewis.com.sign.base.BaseActivity;
import lewis.com.sign.bean.TjBean;
import lewis.com.sign.databinding.ActChatBinding;

public class ChartAct extends BaseActivity<ActChatBinding> {

    private List<TjBean.DataBean> list = new ArrayList<>();

    @NonNull
    @Override
    protected ActChatBinding inflateBinding(@NonNull LayoutInflater inflater) {
        return ActChatBinding.inflate(inflater);
    }

    @SuppressWarnings("unchecked")
    @Override
    public void initView() {
        ArrayList<?> extra = IntentCompat.getSerializableExtra(getIntent(), "list", ArrayList.class);
        if (extra != null) {
            list = (List<TjBean.DataBean>) extra;
        }
        binding.header.tvTitle.setText("图表统计");
        binding.header.ivBack.setVisibility(View.VISIBLE);
        binding.header.ivBack.setOnClickListener(v -> finish());

        binding.barChart.getDescription().setEnabled(false);
        binding.barChart.setExtraOffsets(20, 20, 20, 20);
        setAxis();
        setLegend();
        setData();
    }

    private void setData() {
        List<IBarDataSet> sets = new ArrayList<>();
        List<BarEntry> barEntries = new ArrayList<>();
        for (int i = 0; i < list.size(); i++) {
            TjBean.DataBean dataBean = list.get(i);
            barEntries.add(new BarEntry(i, dataBean.zcnum));
        }

        BarDataSet barDataSet = new BarDataSet(barEntries, "签到次数");
        barDataSet.setValueTextColor(Color.RED);
        barDataSet.setValueTextSize(15f);
        barDataSet.setColor(Color.parseColor("#1AE61A"));
        barDataSet.setValueFormatter(new ValueFormatter() {
            @Override
            public String getBarLabel(BarEntry barEntry) {
                return ((int) barEntry.getY()) + "次";
            }
        });

        sets.add(barDataSet);
        BarData barData = new BarData(sets);
        barData.setBarWidth(0.3f);
        binding.barChart.setData(barData);
        binding.barChart.invalidate();
    }

    private void setLegend() {
        Legend legend = binding.barChart.getLegend();
        legend.setFormSize(12f);
        legend.setTextSize(15f);
        legend.setDrawInside(true);
        legend.setOrientation(Legend.LegendOrientation.VERTICAL);
        legend.setHorizontalAlignment(Legend.LegendHorizontalAlignment.RIGHT);
        legend.setVerticalAlignment(Legend.LegendVerticalAlignment.TOP);
        legend.setYOffset(55f);
        legend.setXOffset(30f);
    }

    private void setAxis() {
        XAxis xAxis = binding.barChart.getXAxis();
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setDrawGridLines(false);
        xAxis.setGranularity(1f);
        xAxis.setLabelCount(Math.max(1, Math.min(list.size(), 5)));
        xAxis.setTextSize(15f);

        final List<String> labelNames = new ArrayList<>();
        for (TjBean.DataBean item : list) {
            labelNames.add(item.stucent != null && item.stucent.name != null ? item.stucent.name : "");
        }
        xAxis.setValueFormatter(new ValueFormatter() {
            @Override
            public String getFormattedValue(float value) {
                int idx = (int) value;
                if (idx >= 0 && idx < labelNames.size()) {
                    return labelNames.get(idx);
                }
                return "";
            }
        });
        xAxis.setYOffset(15);

        YAxis yAxisRight = binding.barChart.getAxisRight();
        yAxisRight.setAxisMaximum(100f);
        yAxisRight.setAxisMinimum(0f);
        yAxisRight.setEnabled(false);

        YAxis yAxisLeft = binding.barChart.getAxisLeft();
        yAxisLeft.setAxisMaximum(100f);
        yAxisLeft.setAxisMinimum(0f);
        yAxisLeft.setTextSize(15f);
    }

    @Override
    public void initData() {
    }
}
