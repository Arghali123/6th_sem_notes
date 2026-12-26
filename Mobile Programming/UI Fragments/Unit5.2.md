# Wiring Widgets in Fragment

Paste this code in the respective files:

**fragment1.xml**
```
<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    android:orientation="vertical"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:padding="16dp">

    <EditText
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:hint="Enter the first number"
        android:inputType="number"
        android:id="@+id/edtFirst"
        android:layout_marginTop="16dp"
        />
    <EditText
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:hint="Enter second number"
        android:inputType="number"
        android:id="@+id/edtSecond"
        android:layout_marginTop="8dp"
        />

    <Button
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:layout_gravity="center"
        android:text="Calculate"
        android:id="@+id/btnCalculate"
        android:layout_marginTop="16dp"
        />

    <TextView
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:text="Result: "
        android:textSize="20sp"
        android:layout_gravity="center"
        android:layout_marginTop="20dp"
        android:id="@+id/txtResult"
        />
</LinearLayout>
```

**Fragment1.java**
```
package com.example.uifragmentd;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.fragment.app.Fragment;

public class Fragment1 extends Fragment {
    EditText editFirst,editSecond;
    Button btnCalculate;
    TextView txtResult;
    //An inflator (also spelled inflater) is a device or pump used to fill something with air or gas
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState)
    {
        //inflate the layout for this fragment
        View view=inflater.inflate(R.layout.fragment1,container,false);

        //wiring up widgets
        editFirst=view.findViewById(R.id.edtFirst);
        editSecond=view.findViewById(R.id.edtSecond);
        btnCalculate=view.findViewById(R.id.btnCalculate);
        txtResult=view.findViewById(R.id.txtResult);

        btnCalculate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String s1 = editFirst.getText().toString().trim();
                String s2 = editSecond.getText().toString().trim();

                if (s1.isEmpty() || s2.isEmpty()) {
                    txtResult.setText("Please enter both numbers");
                    return;
                }

                try {
                    int first = Integer.parseInt(s1);
                    int second = Integer.parseInt(s2);
                    int result = first + second;
                    txtResult.setText("Result: " + result);
                } catch (NumberFormatException e) {
                    txtResult.setText("Please enter valid numbers");
                }
            }
        });

        return view;
    }
}

```

**first_activity.xml**
```
<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    android:orientation="vertical"
    android:layout_width="match_parent"
    android:layout_height="match_parent">

    <fragment
        android:name="com.example.uifragmentd.Fragment1"
        android:id="@+id/fragment1"
        android:layout_weight="1"
        android:layout_width="match_parent"
        android:layout_height="0dp"
        />
</LinearLayout>
```

**FirstActivity.java**
```
package com.example.uifragmentd;

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;

public class FirstActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState)
    {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.first_activity);
    }
}
```

These code will help you to create a simple calculator.