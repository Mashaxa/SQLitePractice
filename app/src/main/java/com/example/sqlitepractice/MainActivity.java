package com.example.sqlitepractice;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity implements View.OnClickListener {

    private static final String LOG_TAG = "myLogs";

    private EditText etName, etEmail, etAge, etSalary;
    private TextView tvOutput;
    private Button btnAdd, btnRead, btnClear;
    private DBHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Находим все элементы
        etName = findViewById(R.id.etName);
        etEmail = findViewById(R.id.etEmail);
        etAge = findViewById(R.id.etAge);
        etSalary = findViewById(R.id.etSalary);
        tvOutput = findViewById(R.id.tvOutput);
        btnAdd = findViewById(R.id.btnAdd);
        btnRead = findViewById(R.id.btnRead);
        btnClear = findViewById(R.id.btnClear);

        // Назначаем слушатели
        btnAdd.setOnClickListener(this);
        btnRead.setOnClickListener(this);
        btnClear.setOnClickListener(this);

        // Создаём объект для работы с БД
        dbHelper = new DBHelper(this);
    }

    @Override
    public void onClick(View v) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues cv = new ContentValues();

        String name = etName.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String ageStr = etAge.getText().toString().trim();
        String salaryStr = etSalary.getText().toString().trim();

        int id = v.getId(); // получаем идентификатор

        if (id == R.id.btnAdd) {
            if (name.isEmpty() || email.isEmpty() || ageStr.isEmpty() || salaryStr.isEmpty()) {
                tvOutput.setText("Заполните все поля");
                dbHelper.close();
                return;
            }
            int age = Integer.parseInt(ageStr);
            double salary = Double.parseDouble(salaryStr);

            cv.put("name", name);
            cv.put("email", email);
            cv.put("age", age);
            cv.put("salary", salary);

            long rowId = db.insert("mytable", null, cv);
            Log.d(LOG_TAG, "row inserted, ID = " + rowId);
            tvOutput.setText("Запись добавлена, ID = " + rowId);
            // Очистить поля
            etName.setText("");
            etEmail.setText("");
            etAge.setText("");
            etSalary.setText("");
        }
        else if (id == R.id.btnRead) {
            Log.d(LOG_TAG, "--- Rows in mytable: ---");
            Cursor c = db.query("mytable", null, null, null, null, null, null);
            StringBuilder sb = new StringBuilder();
            if (c.moveToFirst()) {
                int idColIndex = c.getColumnIndex("id");
                int nameColIndex = c.getColumnIndex("name");
                int emailColIndex = c.getColumnIndex("email");
                int ageColIndex = c.getColumnIndex("age");
                int salaryColIndex = c.getColumnIndex("salary");

                do {
                    String row = "ID = " + c.getInt(idColIndex) +
                            ", name = " + c.getString(nameColIndex) +
                            ", email = " + c.getString(emailColIndex) +
                            ", age = " + c.getInt(ageColIndex) +
                            ", salary = " + c.getDouble(salaryColIndex);
                    Log.d(LOG_TAG, row);
                    sb.append(row).append("\n");
                } while (c.moveToNext());
            } else {
                sb.append("0 rows");
                Log.d(LOG_TAG, "0 rows");
            }
            c.close();
            tvOutput.setText(sb.toString());
        }
        else if (id == R.id.btnClear) {
            Log.d(LOG_TAG, "--- Clear mytable: ---");
            int clearCount = db.delete("mytable", null, null);
            Log.d(LOG_TAG, "deleted rows count = " + clearCount);
            tvOutput.setText("Удалено записей: " + clearCount);
        }

        dbHelper.close();
    }

    // Вложенный класс для работы с БД
    class DBHelper extends SQLiteOpenHelper {

        public DBHelper(Context context) {
            super(context, "myDB", null, 1);
        }

        @Override
        public void onCreate(SQLiteDatabase db) {
            Log.d(LOG_TAG, "--- onCreate database ---");
            db.execSQL("create table mytable ("
                    + "id integer primary key autoincrement,"
                    + "name text,"
                    + "email text,"
                    + "age integer,"
                    + "salary real" + ");");
        }

        @Override
        public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
            // Не используется в данной версии
        }
    }
}