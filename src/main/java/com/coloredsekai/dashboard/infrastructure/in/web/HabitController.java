package com.coloredsekai.dashboard.infrastructure.in.web;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.coloredsekai.dashboard.application.port.in.CreateHabitUseCase;
import com.coloredsekai.dashboard.application.port.in.CreateHabitUseCase.CreateHabitCommand;
import com.coloredsekai.dashboard.application.port.in.ArchiveHabitUseCase;
import com.coloredsekai.dashboard.application.port.in.DeleteHabitUseCase;
import com.coloredsekai.dashboard.application.port.in.ListActiveHabitsUseCase;
import com.coloredsekai.dashboard.application.port.in.RenameHabitUseCase;
import com.coloredsekai.dashboard.application.port.in.RenameHabitUseCase.RenameHabitCommand;
import com.coloredsekai.dashboard.domain.HabitCategory;
import com.coloredsekai.dashboard.domain.HabitId;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/habits")
@Tag(name = "Habits")
public class HabitController {

    private final CreateHabitUseCase createHabit;
    private final ListActiveHabitsUseCase listActiveHabits;
    private final RenameHabitUseCase renameHabit;
    private final ArchiveHabitUseCase archiveHabit;
    private final DeleteHabitUseCase deleteHabit;

    public HabitController(
            CreateHabitUseCase createHabit,
            ListActiveHabitsUseCase listActiveHabits,
            RenameHabitUseCase renameHabit,
            ArchiveHabitUseCase archiveHabit,
            DeleteHabitUseCase deleteHabit) {
        this.createHabit = createHabit;
        this.listActiveHabits = listActiveHabits;
        this.renameHabit = renameHabit;
        this.archiveHabit = archiveHabit;
        this.deleteHabit = deleteHabit;
    }

    @GetMapping
    @Operation(summary = "Lister les habitudes actives d'une catégorie, triées par position")
    @ApiResponse(responseCode = "200", description = "Liste des habitudes non archivées de la catégorie")
    @ApiResponse(responseCode = "400", description = "Catégorie absente ou inconnue (tracker, morning, afternoon, evening, self_care ou supplement)")
    public List<HabitResponse> listActive(@RequestParam String category) {
        return listActiveHabits.listActive(HabitCategory.fromValue(category)).stream()
                .map(HabitResponse::from)
                .toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Créer une habitude")
    @ApiResponse(responseCode = "201", description = "Habitude créée")
    @ApiResponse(responseCode = "400", description = "Nom, catégorie ou requête invalide")
    @ApiResponse(responseCode = "409", description = "Position déjà prise par une habitude active de la catégorie")
    public CreatedResponse create(@Valid @RequestBody CreateHabitRequest request) {
        HabitId id = createHabit.create(new CreateHabitCommand(
                request.name(), request.position(), HabitCategory.fromValue(request.category())));
        return new CreatedResponse(id.value());
    }

    @PutMapping("/{habitId}/name")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Renommer une habitude")
    @ApiResponse(responseCode = "204", description = "Habitude renommée")
    @ApiResponse(responseCode = "400", description = "Nom ou identifiant invalide")
    @ApiResponse(responseCode = "404", description = "Habitude inconnue")
    @ApiResponse(responseCode = "409", description = "Habitude archivée")
    public void rename(@PathVariable UUID habitId, @Valid @RequestBody RenameHabitRequest request) {
        renameHabit.rename(new RenameHabitCommand(habitId, request.name()));
    }

    @PostMapping("/{habitId}/archive")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(
            summary = "Archiver une habitude",
            description = "Idempotent : archiver une habitude déjà archivée garde la première date d'archivage")
    @ApiResponse(responseCode = "204", description = "Habitude archivée")
    @ApiResponse(responseCode = "400", description = "Identifiant invalide")
    @ApiResponse(responseCode = "404", description = "Habitude inconnue")
    public void archive(@PathVariable UUID habitId) {
        archiveHabit.archive(habitId);
    }

    @DeleteMapping("/{habitId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(
            summary = "Supprimer définitivement une habitude",
            description = "Irréversible : supprime aussi tout son historique. Pour la masquer en gardant les données, l'archiver.")
    @ApiResponse(responseCode = "204", description = "Habitude supprimée")
    @ApiResponse(responseCode = "400", description = "Identifiant invalide")
    @ApiResponse(responseCode = "404", description = "Habitude inconnue")
    public void delete(@PathVariable UUID habitId) {
        deleteHabit.delete(habitId);
    }
}
