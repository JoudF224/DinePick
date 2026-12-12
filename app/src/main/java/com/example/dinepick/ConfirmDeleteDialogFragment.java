package com.example.dinepick;

import android.app.Dialog;
import android.content.Context;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.DialogFragment;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;

// Shared confirmation dialog used before deleting a category or a restaurant (Fragment)
public class ConfirmDeleteDialogFragment extends DialogFragment {

    // Tag used when the dialog is shown with the FragmentManager
    public static final String TAG = "ConfirmDeleteDialog";

    // Keys used to save the dialog data in the arguments Bundle
    private static final String ARG_ITEM_ID = "item_id";
    private static final String ARG_TITLE = "title";
    private static final String ARG_MESSAGE = "message";

    // Implemented by the screen that shows the dialog to perform the delete
    public interface Listener {
        void onDeleteConfirmed(int itemId);
    }

    // The screen that receives the delete confirmation
    private Listener listener;

    // Create the dialog and save its data in a Bundle so it is kept on screen rotation
    public static ConfirmDeleteDialogFragment newInstance(int itemId, String title, String message) {
        Bundle args = new Bundle();
        args.putInt(ARG_ITEM_ID, itemId);
        args.putString(ARG_TITLE, title);
        args.putString(ARG_MESSAGE, message);

        ConfirmDeleteDialogFragment fragment = new ConfirmDeleteDialogFragment();
        fragment.setArguments(args);
        return fragment;
    }

    // Connect the dialog to the screen when the fragment is attached
    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        if (context instanceof Listener) {
            listener = (Listener) context;
        } else {
            throw new IllegalStateException(context + " must implement ConfirmDeleteDialogFragment.Listener");
        }
    }

    // Build the dialog with a title, a message, Cancel and Delete buttons
    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        Bundle args = requireArguments();
        int itemId = args.getInt(ARG_ITEM_ID);

        return new MaterialAlertDialogBuilder(requireContext())
                .setTitle(args.getString(ARG_TITLE))
                .setMessage(args.getString(ARG_MESSAGE))
                .setBackground(ContextCompat.getDrawable(requireContext(), R.drawable.bg_dialog))
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Delete", (dialog, which) -> listener.onDeleteConfirmed(itemId))
                .create();
    }

    // Color the Delete button red when the dialog is displayed
    @Override
    public void onStart() {
        super.onStart();
        AlertDialog dialog = (AlertDialog) getDialog();
        if (dialog != null) {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                    .setTextColor(ContextCompat.getColor(requireContext(), R.color.error));
        }
    }

    // Remove the connection to the screen when the fragment is detached
    @Override
    public void onDetach() {
        super.onDetach();
        listener = null;
    }
}
