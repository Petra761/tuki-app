package bo.tuki.app.feature.movements.data

import bo.tuki.app.feature.movements.domain.MovementsRepository
import bo.tuki.app.feature.movements.domain.SaveMovementUseCase
import bo.tuki.app.feature.movements.ui.MovementDetailViewModel
import bo.tuki.app.feature.movements.ui.MovementFormViewModel
import bo.tuki.app.feature.movements.ui.MovementsViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val movementsModule = module {
    single<MovementsRepository> {
        OfflineFirstMovements(
            movementDao = get(),
            accountDao = get(),
            categoryDao = get(),
            syncCoordinator = get(),
        )
    }
    factory { SaveMovementUseCase(repository = get()) }
    viewModel { parameters ->
        MovementsViewModel(
            initialAccountId = parameters.getOrNull(),
            listAccounts = get(),
            manageCategories = get(),
            repository = get(),
        )
    }
    viewModel { (movementId: String) ->
        MovementDetailViewModel(movementId = movementId, repository = get())
    }
    viewModel { (typeName: String, movementId: String?, rejectedId: String?) ->
        MovementFormViewModel(
            typeName = typeName,
            movementId = movementId,
            rejectedId = rejectedId,
            rejectedChanges = get(),
            listAccounts = get(),
            manageCategories = get(),
            repository = get(),
            saveMovement = get(),
        )
    }
}
