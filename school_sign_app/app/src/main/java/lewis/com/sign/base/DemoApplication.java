package lewis.com.sign.base;

import android.app.Application;
import android.content.Context;

public class DemoApplication extends Application {
    private static Application instance;

    @Override
    public void onCreate() {
        super.onCreate();
        instance = this;
    }

    public static Context getAppContext() {
        return instance;
    }
}
