package com.example.rmp_lab7;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.fragment.app.Fragment;

public class NoteDetailFragment extends Fragment {
    private Note note;

    public static NoteDetailFragment newInstance(Note note) {
        NoteDetailFragment fragment = new NoteDetailFragment();
        Bundle args = new Bundle();
        args.putLong("id", note.id);
        args.putString("title", note.title);
        args.putString("date", note.date);
        args.putString("place", note.place);
        args.putString("text", note.text);
        args.putString("emotion", note.emotion);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_detail, container, false);

        Bundle args = getArguments();
        if (args != null) {
            note = new Note(
                    args.getLong("id"),
                    args.getString("title"),
                    args.getString("date"),
                    args.getString("place"),
                    args.getString("text"),
                    args.getString("emotion")
            );
        }

        TextView textTitle = view.findViewById(R.id.text_title);
        TextView textDate = view.findViewById(R.id.text_date);
        TextView textPlace = view.findViewById(R.id.text_place);
        TextView textEmotion = view.findViewById(R.id.text_emotion);
        TextView textContent = view.findViewById(R.id.text_content);

        if (note != null) {
            textTitle.setText(note.title);
            textDate.setText(note.date);
            textPlace.setText(note.place);
            textEmotion.setText(note.emotion != null && !note.emotion.isEmpty() ?
                    note.emotion : getString(R.string.no_emotion));
            textContent.setText(note.text);
        }

        Button btnEdit = view.findViewById(R.id.btn_edit);
        Button btnDelete = view.findViewById(R.id.btn_delete);

        btnEdit.setOnClickListener(v -> editNote());
        btnDelete.setOnClickListener(v -> deleteNote());

        return view;
    }

    private void editNote() {
        if (note == null) return;

        AddNoteFragment editFragment = new AddNoteFragment();
        Bundle args = new Bundle();
        args.putLong("id", note.id);
        args.putString("title", note.title);
        args.putString("date", note.date);
        args.putString("place", note.place);
        args.putString("text", note.text);
        args.putString("emotion", note.emotion);
        editFragment.setArguments(args);

        MainActivity activity = (MainActivity) getActivity();
        if (activity != null) {
            activity.loadFragment(editFragment);
        }
    }

    private void deleteNote() {
        if (note == null) return;

        DatabaseHelper dbHelper = new DatabaseHelper(getContext());
        dbHelper.deleteNote(note.id);
        Toast.makeText(getContext(), getString(R.string.note_deleted), Toast.LENGTH_SHORT).show();

        if (getActivity() != null) {
            getActivity().getSupportFragmentManager().popBackStack();
        }
    }
}