package com.example.dinepick;

import android.app.Dialog;
import android.content.Context;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.DialogFragment;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

// Dialog used by the admin to add or edit a category (Fragment)
public class CategoryDialogFragment extends DialogFragment {

    // Tag used when the dialog is shown with the FragmentManager
    public static final String TAG = "CategoryDialog";

    // Keys used to save the dialog data in the arguments Bundle
    private static final String ARG_CATEGORY_ID = "category_id";
    private static final String ARG_CATEGORY_NAME = "category_name";
    // Category ID value used in Add mode
    private static final int NEW_CATEGORY = -1;

    // Implemented by ManageCategoriesActivity to refresh the list after saving
    public interface Listener {
        void onCategorySaved();
    }

    // The screen that receives the save result
    private Listener listener;

    // Create the dialog in Add mode
    public static CategoryDialogFragment newInstance() {
        return newInstance(NEW_CATEGORY, "");
    }

    // Create the dialog in Edit mode and save its data in a Bundle so it is kept on screen rotation
    public static CategoryDialogFragment newInstance(int categoryId, String categoryName) {
        Bundle args = new Bundle();
        args.putInt(ARG_CATEGORY_ID, categoryId);
        args.putString(ARG_CATEGORY_NAME, categoryName);

        CategoryDialogFragment fragment = new CategoryDialogFragment();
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
            throw new IllegalStateException(context + " must implement CategoryDialogFragment.Listener");
        }
    }

    // Build the dialog from dialog_category.xml
    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        // Read the dialog data and check if it is Add or Edit mode
        Bundle args = requireArguments();
        int categoryId = args.getInt(ARG_CATEGORY_ID, NEW_CATEGORY);
        String oldName = args.getString(ARG_CATEGORY_NAME, "");
        boolean isEdit = categoryId != NEW_CATEGORY;

        // Inflate the dialog layout and connect its views
        View view = requireActivity().getLayoutInflater().inflate(R.layout.dialog_category, null);
        TextView tvDialogTitle = view.findViewById(R.id.tvDialogTitle);
        TextInputLayout tilCategoryName = view.findViewById(R.id.tilCategoryName);
        TextInputEditText etCategoryName = view.findViewById(R.id.etCategoryName);
        MaterialButton btnCancel = view.findViewById(R.id.btnCancel);
        MaterialButton btnSave = view.findViewById(R.id.btnSave);

        // Set the title and fill the name in Edit mode (only the first time, not after rotation)
        tvDialogTitle.setText(isEdit ? "Edit category" : "New category");
        if (isEdit && savedInstanceState == null) {
            etCategoryName.setText(oldName);
            etCategoryName.setSelection(oldName.length());
        }

        // Cancel closes the dialog
        btnCancel.setOnClickListener(v -> dismiss());

        btnSave.setOnClickListener(v -> {
            tilCategoryName.setError(null);
            String name = etCategoryName.getText() == null
                    ? "" : etCategoryName.getText().toString().trim();

            // The category name is required
            if (name.isEmpty()) {
                tilCategoryName.setError("Category name is required");
                return;
            }

            // Close the dialog if the name was not changed
            if (isEdit && name.equals(oldName)) {
                dismiss();
                return;
            }

            // Save the category in the database (add or update)
            DatabaseHelper db = new DatabaseHelper(requireContext());
            boolean ok = isEdit
                    ? db.updateCategory(categoryId, name)
                    : db.addCategory(name);
            db.close();

            // Saving fails if a category with the same name already exists
            if (!ok) {
                tilCategoryName.setError("This category already exists");
                return;
            }

            // Show a message, refresh the list and close the dialog
            Toast.makeText(requireContext(), isEdit ? "Category updated" : "Category added",
                    Toast.LENGTH_SHORT).show();
            listener.onCategorySaved();
            dismiss();
        });

        // Create the dialog with the custom layout and rounded background
        return new MaterialAlertDialogBuilder(requireContext())
                .setView(view)
                .setBackground(ContextCompat.getDrawable(requireContext(), R.drawable.bg_dialog))
                .create();
    }

    // Remove the connection to the screen when the fragment is detached
    @Override
    public void onDetach() {
        super.onDetach();
        listener = null;
    }
}
