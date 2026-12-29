package app.grapheneos.backup.ui.choose.folders.screen

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.grapheneos.backup.source.d2d.data.InventorySource
import app.grapheneos.backup.source.d2d.data.model.CategoryInventory
import app.grapheneos.backup.source.d2d.data.model.Folder
import app.grapheneos.backup.source.d2d.data.model.FolderPath
import app.grapheneos.backup.ui.choose.category.screen.catchInventoryFailure
import app.grapheneos.backup.ui.choose.category.screen.model.CategoryEffect
import app.grapheneos.backup.ui.choose.data.SelectionRepository
import app.grapheneos.backup.ui.choose.data.model.FolderCategory
import app.grapheneos.backup.ui.choose.data.model.ItemSelection
import app.grapheneos.backup.ui.choose.data.model.foldersToCopy
import app.grapheneos.backup.ui.choose.data.model.includes
import app.grapheneos.backup.ui.choose.folders.screen.model.FolderUiModel
import app.grapheneos.backup.ui.choose.folders.screen.model.FoldersUiState
import app.grapheneos.backup.ui.navigation.ConnectionId
import kotlinx.collections.immutable.toPersistentList
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

internal interface FoldersScreenModel {
    val uiState: StateFlow<FoldersUiState>
    val effects: Flow<CategoryEffect>

    fun onSelectAllClick()

    fun onFolderCheckedChange(path: FolderPath?, checked: Boolean)
}

internal class FoldersViewModel(
    private val connectionId: ConnectionId,
    private val category: FolderCategory,
    private val inventorySource: InventorySource,
    private val selectionRepository: SelectionRepository,
    private val mainDispatcher: CoroutineDispatcher,
) : ViewModel(),
    FoldersScreenModel {

    private val _uiState = MutableStateFlow<FoldersUiState>(FoldersUiState.Counting)
    override val uiState: StateFlow<FoldersUiState> = _uiState.asStateFlow()

    private val _effects = Channel<CategoryEffect>(Channel.BUFFERED)
    override val effects: Flow<CategoryEffect> = _effects.receiveAsFlow()

    private var folders: List<Folder>? = null

    private var selection: ItemSelection<FolderPath?> = ItemSelection.Everything

    init {
        // Both start without waiting for the dispatcher, so an inventory that is already counted
        // shows from the first frame. combine() can't replace them: it collects in coroutines that
        // do wait, so the folders would appear a few frames after the screen opens.
        viewModelScope.launch(
            context = mainDispatcher,
            start = CoroutineStart.UNDISPATCHED,
        ) {
            selectionRepository.observeSelection(connectionId = connectionId)
                .collect { current ->
                    selection = current.foldersToCopy(category = category)
                    updateUiState()
                }
        }

        viewModelScope.launch(
            context = mainDispatcher,
            start = CoroutineStart.UNDISPATCHED,
        ) {
            inventorySource.observeInventory()
                .catchInventoryFailure(onFailure = _effects::send)
                .collect { counted ->
                    folders = counted.foldersIn(category = category)
                    updateUiState()
                }
        }
    }

    override fun onSelectAllClick() {
        val current = _uiState.value

        if (current is FoldersUiState.Counted) {
            val allPaths = current.paths()

            selectionRepository.setFoldersChecked(
                connectionId = connectionId,
                category = category,
                paths = allPaths,
                checked = current.selectedCount < current.folders.size,
                allPaths = allPaths,
            )
        }
    }

    override fun onFolderCheckedChange(path: FolderPath?, checked: Boolean) {
        val current = _uiState.value

        if (current is FoldersUiState.Counted) {
            selectionRepository.setFoldersChecked(
                connectionId = connectionId,
                category = category,
                paths = setOf(path),
                checked = checked,
                allPaths = current.paths(),
            )
        }
    }

    private fun updateUiState() {
        _uiState.update { foldersUiStateOf(folders = folders, selection = selection) }
    }
}

private fun FoldersUiState.Counted.paths(): Set<FolderPath?> {
    return folders.map(FolderUiModel::path).toSet()
}

private fun List<CategoryInventory>.foldersIn(category: FolderCategory): List<Folder>? {
    return when (category) {
        FolderCategory.PHOTOS -> {
            filterIsInstance<CategoryInventory.Photos>().firstOrNull()?.folders
        }

        FolderCategory.FILES -> {
            filterIsInstance<CategoryInventory.Files>().firstOrNull()?.folders
        }
    }
}

private fun foldersUiStateOf(
    folders: List<Folder>?,
    selection: ItemSelection<FolderPath?>,
): FoldersUiState {
    return when {
        folders == null -> FoldersUiState.Counting
        folders.isEmpty() -> FoldersUiState.NoFolders
        else -> countedFoldersOf(folders = folders, selection = selection)
    }
}

private fun countedFoldersOf(
    folders: List<Folder>,
    selection: ItemSelection<FolderPath?>,
): FoldersUiState.Counted {
    val repeatedNames = folders
        .groupingBy { folder -> folder.path?.name }
        .eachCount()
        .filterValues { count -> count > 1 }
        .keys

    return FoldersUiState.Counted(
        folders = folders
            .sortedWith(
                compareByDescending(Folder::sizeBytes).thenBy { folder -> folder.path?.value },
            )
            .map { folder ->
                FolderUiModel(
                    path = folder.path,
                    hasRepeatedName = folder.path?.name in repeatedNames,
                    itemCount = folder.itemCount,
                    sizeBytes = folder.sizeBytes,
                    checked = selection.includes(item = folder.path),
                )
            }
            .toPersistentList(),
    )
}
