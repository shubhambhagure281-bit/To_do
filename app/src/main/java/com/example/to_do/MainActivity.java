package com.example.to_do;

import android.database.Cursor;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    private EditText etId, etName, etRoll, etSearch;
    private Button btnAdd, btnUpdate, btnDelete;
    private ListView lvTasks;
    private TextView tvResult, tvCount;
    private ArrayList<String> taskList;
    private ArrayAdapter<String> adapter;
    private int selectedPosition = -1;
    private DHelper myDb;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        myDb = new DHelper(this);

        // Initialize Views
        etId = findViewById(R.id.et_id);
        etName = findViewById(R.id.et_name);
        etRoll = findViewById(R.id.et_roll);
        etSearch = findViewById(R.id.et_search);
        btnAdd = findViewById(R.id.btn_add);
        btnUpdate = findViewById(R.id.btn_update);
        btnDelete = findViewById(R.id.btn_delete);
        lvTasks = findViewById(R.id.lv_tasks);
        tvResult = findViewById(R.id.tv_result);
        tvCount = findViewById(R.id.tv_count);

        taskList = new ArrayList<>();
        adapter = new ArrayAdapter<>(this, R.layout.list_item, R.id.tv_item_text, taskList);
        lvTasks.setAdapter(adapter);

        // Auto-fill fields when an item is clicked
        lvTasks.setOnItemClickListener((parent, view, position, id) -> {
            selectedPosition = position;
            String selectedItem = taskList.get(position);
            
            try {
                // Parse ID: 1, Name: John, Roll: 101
                String[] parts = selectedItem.split(", ");
                String idPart = parts[0].replace("ID: ", "").trim();
                String namePart = parts[1].replace("Name: ", "").trim();
                String rollPart = parts[2].replace("Roll: ", "").trim();

                etId.setText(idPart);
                etName.setText(namePart);
                etRoll.setText(rollPart);
                tvResult.setText("Selected Student ID: " + idPart);
            } catch (Exception e) {
                Toast.makeText(this, "Error selecting item", Toast.LENGTH_SHORT).show();
            }
        });

        // Add Data
        btnAdd.setOnClickListener(v -> {
            String nameVal = etName.getText().toString().trim();
            String rollVal = etRoll.getText().toString().trim();

            if (!nameVal.isEmpty() && !rollVal.isEmpty()) {
                boolean isInserted = myDb.insertData(nameVal, rollVal);
                if (isInserted) {
                    tvResult.setText("Inserted: " + nameVal);
                    clearFields();
                    refreshList();
                } else {
                    tvResult.setText("Error: Insertion Failed");
                }
            } else {
                tvResult.setText("Fill Name and Roll");
            }
        });

        // Update Data
        btnUpdate.setOnClickListener(v -> {
            String idVal = etId.getText().toString().trim();
            String nameVal = etName.getText().toString().trim();
            String rollVal = etRoll.getText().toString().trim();

            if (!idVal.isEmpty() && !nameVal.isEmpty() && !rollVal.isEmpty()) {
                boolean isUpdated = myDb.updateData(idVal, nameVal, rollVal);
                if (isUpdated) {
                    tvResult.setText("Updated Student ID: " + idVal);
                    clearFields();
                    refreshList();
                } else {
                    tvResult.setText("Error: Update Failed");
                }
            } else {
                tvResult.setText("Select a student to update");
            }
        });

        // Delete Data
        btnDelete.setOnClickListener(v -> {
            String idVal = etId.getText().toString().trim();
            if (!idVal.isEmpty()) {
                Integer deletedRows = myDb.deleteData(idVal);
                if (deletedRows > 0) {
                    tvResult.setText("Deleted Student ID: " + idVal);
                    clearFields();
                    refreshList();
                } else {
                    tvResult.setText("ID " + idVal + " not found");
                }
            } else {
                tvResult.setText("Enter/Select ID to delete");
            }
        });

        // Real-time Search
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                searchList(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        refreshList();
    }

    private void clearFields() {
        etId.setText("");
        etName.setText("");
        etRoll.setText("");
        selectedPosition = -1;
    }

    private void refreshList() {
        taskList.clear();
        Cursor res = myDb.getAllData();
        if (res != null && res.getCount() > 0) {
            while (res.moveToNext()) {
                taskList.add("ID: " + res.getString(0) + ", Name: " + res.getString(1) + ", Roll: " + res.getString(2));
            }
        }
        adapter.notifyDataSetChanged();
        tvCount.setText("Total Students: " + myDb.getStudentCount());
    }

    private void searchList(String query) {
        taskList.clear();
        Cursor res = myDb.searchData(query);
        if (res != null && res.getCount() > 0) {
            while (res.moveToNext()) {
                taskList.add("ID: " + res.getString(0) + ", Name: " + res.getString(1) + ", Roll: " + res.getString(2));
            }
        }
        adapter.notifyDataSetChanged();
    }
}
