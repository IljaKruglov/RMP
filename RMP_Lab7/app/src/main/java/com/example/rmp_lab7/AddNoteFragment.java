package com.example.rmp_lab7;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.fragment.app.Fragment;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class AddNoteFragment extends Fragment {
    private EditText editTitle, editDate, editPlace, editEmotion, editText;
    private TextView textDateDisplay;
    private Calendar selectedDate;
    private Note existingNote = null;

    private SimpleDateFormat dateFormatter;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_add, container, false);

        editTitle = view.findViewById(R.id.edit_title);
        textDateDisplay = view.findViewById(R.id.text_date_display);
        editDate = view.findViewById(R.id.edit_date); // Скрытое поле
        editPlace = view.findViewById(R.id.edit_place);
        editEmotion = view.findViewById(R.id.edit_emotion);
        editText = view.findViewById(R.id.edit_text);

        Button btnPickDate = view.findViewById(R.id.btn_pick_date);
        Button btnSave = view.findViewById(R.id.btn_save);
        Button btnCancel = view.findViewById(R.id.btn_cancel);

        // Инициализируем формат даты из ресурсов
        dateFormatter = new SimpleDateFormat(
                getString(R.string.date_format),
                Locale.getDefault()
        );

        // Инициализируем календарь текущей датой
        selectedDate = Calendar.getInstance();

        // Обработчик для кнопки выбора даты
        btnPickDate.setOnClickListener(v -> showDatePicker());

        // Проверяем, передана ли заметка для редактирования
        Bundle args = getArguments();
        if (args != null && args.containsKey("id")) {
            existingNote = new Note(
                    args.getLong("id"),
                    args.getString("title"),
                    args.getString("date"),
                    args.getString("place"),
                    args.getString("text"),
                    args.getString("emotion")
            );

            // Заполняем поля
            editTitle.setText(existingNote.title);

            // Устанавливаем дату если она есть
            if (existingNote.date != null && !existingNote.date.isEmpty()) {
                textDateDisplay.setText(existingNote.date);
                editDate.setText(existingNote.date);

                // Парсим строку даты в Calendar
                try {
                    String[] dateParts;
                    if (getString(R.string.date_format).contains("dd.MM.yyyy")) {
                        // Русский формат: дд.мм.гггг
                        dateParts = existingNote.date.split("\\.");
                        int day = Integer.parseInt(dateParts[0]);
                        int month = Integer.parseInt(dateParts[1]) - 1;
                        int year = Integer.parseInt(dateParts[2]);
                        selectedDate.set(year, month, day);
                    } else {
                        // Английский формат: мм/дд/гггг
                        dateParts = existingNote.date.split("/");
                        int month = Integer.parseInt(dateParts[0]) - 1;
                        int day = Integer.parseInt(dateParts[1]);
                        int year = Integer.parseInt(dateParts[2]);
                        selectedDate.set(year, month, day);
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }

            editPlace.setText(existingNote.place);
            editEmotion.setText(existingNote.emotion);
            editText.setText(existingNote.text);

            btnSave.setText(getString(R.string.btn_update));
        }

        btnSave.setOnClickListener(v -> saveNote());
        btnCancel.setOnClickListener(v -> goBack());

        return view;
    }

    private void showDatePicker() {
        int year = selectedDate.get(Calendar.YEAR);
        int month = selectedDate.get(Calendar.MONTH);
        int day = selectedDate.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePickerDialog = new DatePickerDialog(
                requireContext(),
                new DatePickerDialog.OnDateSetListener() {
                    @Override
                    public void onDateSet(DatePicker view, int year, int month, int dayOfMonth) {
                        // Обновляем выбранную дату
                        selectedDate.set(year, month, dayOfMonth);

                        // Форматируем дату в строку
                        String formattedDate = dateFormatter.format(selectedDate.getTime());

                        // Обновляем отображение
                        textDateDisplay.setText(formattedDate);
                        editDate.setText(formattedDate);
                    }
                },
                year, month, day
        );

        datePickerDialog.show();
    }

    private void saveNote() {
        String title = editTitle.getText().toString();
        String date = editDate.getText().toString(); // Дата из скрытого поля
        String place = editPlace.getText().toString();
        String emotion = editEmotion.getText().toString();
        String text = editText.getText().toString();

        if (title.isEmpty()) {
            editTitle.setError(getString(R.string.required_field));
            return;
        }

        if (date.isEmpty() || date.equals(getString(R.string.no_date_selected))) {
            Toast.makeText(getContext(), getString(R.string.select_date), Toast.LENGTH_SHORT).show();
            return;
        }

        DatabaseHelper dbHelper = new DatabaseHelper(getContext());

        if (existingNote != null) {
            // Обновляем существующую заметку
            dbHelper.updateNote(existingNote.id, title, date, place, text, emotion);
            Toast.makeText(getContext(), getString(R.string.success), Toast.LENGTH_SHORT).show();
        } else {
            // Добавляем новую заметку
            dbHelper.addNote(title, date, place, text, emotion);
            Toast.makeText(getContext(), getString(R.string.success), Toast.LENGTH_SHORT).show();
        }
        goBack();
    }

    private void goBack() {
        getActivity().getSupportFragmentManager().popBackStack();
    }
}