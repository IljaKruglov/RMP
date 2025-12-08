package com.example.rmp_lab7;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;
import androidx.fragment.app.Fragment;
import java.util.ArrayList;

public class NoteListFragment extends Fragment {
    private ListView listView;
    private DatabaseHelper dbHelper;
    private ArrayList<Note> notesList;
    private TextView emptyView;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_list, container, false);

        listView = view.findViewById(R.id.listView);
        dbHelper = new DatabaseHelper(getContext());

        // Создаем TextView для пустого списка
        emptyView = new TextView(getContext());
        emptyView.setText(getString(R.string.empty_list));
        emptyView.setTextSize(18);
        emptyView.setGravity(android.view.Gravity.CENTER);
        ((ViewGroup) listView.getParent()).addView(emptyView);
        listView.setEmptyView(emptyView);

        view.findViewById(R.id.btn_add).setOnClickListener(v -> {
            MainActivity activity = (MainActivity) getActivity();
            if (activity != null) {
                activity.loadFragment(new AddNoteFragment());
            }
        });

        loadNotes();
        return view;
    }

    private void loadNotes() {
        notesList = dbHelper.getAllNotes();
        ArrayList<String> titles = new ArrayList<>();
        for (Note note : notesList) {
            String emotionDisplay = note.emotion != null && !note.emotion.isEmpty() ?
                    " " + note.emotion : "";
            titles.add(note.title + emotionDisplay + "\n" + note.date + " • " + note.place);
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                getContext(),
                android.R.layout.simple_list_item_1,
                titles
        );
        listView.setAdapter(adapter);

        listView.setOnItemClickListener((parent, view, position, id) -> {
            Note selectedNote = notesList.get(position);
            MainActivity activity = (MainActivity) getActivity();
            if (activity != null) {
                activity.loadFragment(NoteDetailFragment.newInstance(selectedNote));
            }
        });
    }
}