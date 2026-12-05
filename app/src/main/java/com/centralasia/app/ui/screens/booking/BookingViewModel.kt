package com.centralasia.app.ui.screens.booking

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.centralasia.app.data.local.BookingEntity
import com.centralasia.app.data.model.BookingKind
import com.centralasia.app.data.model.BookingStatus
import com.centralasia.app.data.model.City
import com.centralasia.app.data.model.ServiceCategory
import com.centralasia.app.data.model.ServiceItem
import com.centralasia.app.data.prefs.UserPreferencesRepository
import com.centralasia.app.data.repository.BookingRepository
import com.centralasia.app.data.repository.ServiceRepository
import com.centralasia.app.ui.navigation.Routes
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class BookingField { SERVICE_TYPE, DATE, TIME, LOCATION, CONTACT_NAME, CONTACT_PHONE }

data class BookingFormState(
    val loading: Boolean = true,
    val isEdit: Boolean = false,
    val bookingId: Long = 0L,
    val category: ServiceCategory = ServiceCategory.LOCAL,
    val item: ServiceItem? = null,
    val serviceType: String = "",
    val city: City = City.ALMATY,
    val date: String = "",
    val time: String = "",
    val location: String = "",
    val requirement: String = "",
    val contactName: String = "",
    val contactPhone: String = "",
    val status: BookingStatus = BookingStatus.PENDING,
    val createdAt: Long? = null,
    val errors: Map<BookingField, String> = emptyMap(),
    val submitting: Boolean = false,
    val submittedId: Long? = null,
) {
    val kind: BookingKind get() = category.bookingKind
}

class BookingViewModel(
    savedStateHandle: SavedStateHandle,
    private val serviceRepository: ServiceRepository,
    private val bookingRepository: BookingRepository,
    private val preferencesRepository: UserPreferencesRepository,
) : ViewModel() {

    private val bookingId: Long = savedStateHandle.get<Long>(Routes.Args.BOOKING_ID) ?: 0L
    private val itemId: String? = savedStateHandle.get<String>(Routes.Args.ITEM_ID)
    private val categoryKey: String? = savedStateHandle.get<String>(Routes.Args.CATEGORY)

    private val _state = MutableStateFlow(BookingFormState())
    val state: StateFlow<BookingFormState> = _state.asStateFlow()

    val timeOptions: List<String> = (8..20).map { String.format("%02d:00", it) } + "All day"

    init {
        viewModelScope.launch {
            if (bookingId != 0L) loadExisting() else prefillNew()
        }
    }

    /** Update: load a saved record into the form. */
    private suspend fun loadExisting() {
        val entity = bookingRepository.getBooking(bookingId)
        if (entity == null) {
            _state.update { it.copy(loading = false) }
            return
        }
        _state.value = BookingFormState(
            loading = false,
            isEdit = true,
            bookingId = entity.id,
            category = ServiceCategory.fromKey(entity.category) ?: ServiceCategory.LOCAL,
            item = entity.itemId?.let(serviceRepository::getItem),
            serviceType = entity.serviceType,
            city = City.fromKey(entity.city) ?: City.ALMATY,
            date = entity.date,
            time = entity.time,
            location = entity.location,
            requirement = entity.requirement,
            contactName = entity.contactName,
            contactPhone = entity.contactPhone,
            status = BookingStatus.fromName(entity.status),
            createdAt = entity.createdAt,
        )
    }

    private suspend fun prefillNew() {
        val prefs = preferencesRepository.userPreferences.first()
        val item = itemId?.let(serviceRepository::getItem)
        val category = item?.category ?: ServiceCategory.fromKey(categoryKey) ?: ServiceCategory.LOCAL
        _state.value = BookingFormState(
            loading = false,
            category = category,
            item = item,
            serviceType = item?.tags?.firstOrNull().orEmpty(),
            city = item?.city ?: prefs.city,
            contactName = prefs.nickname.orEmpty(),
        )
    }

    fun onServiceType(value: String) = edit(BookingField.SERVICE_TYPE) { copy(serviceType = value) }
    fun onCity(value: City) = _state.update { it.copy(city = value) }
    fun onDate(value: String) = edit(BookingField.DATE) { copy(date = value) }
    fun onTime(value: String) = edit(BookingField.TIME) { copy(time = value) }
    fun onLocation(value: String) = edit(BookingField.LOCATION) { copy(location = value) }
    fun onRequirement(value: String) = _state.update { it.copy(requirement = value.take(300)) }
    fun onContactName(value: String) = edit(BookingField.CONTACT_NAME) { copy(contactName = value) }
    fun onContactPhone(value: String) = edit(BookingField.CONTACT_PHONE) { copy(contactPhone = value) }

    /** Updates a field and clears its error message. */
    private fun edit(field: BookingField, change: BookingFormState.() -> BookingFormState) {
        _state.update { it.change().copy(errors = it.errors - field) }
    }

    private fun validate(s: BookingFormState): Map<BookingField, String> = buildMap {
        if (s.serviceType.isBlank()) put(BookingField.SERVICE_TYPE, "Please choose a service type")
        if (s.date.isBlank()) put(BookingField.DATE, "Please choose a service date")
        if (s.time.isBlank()) put(BookingField.TIME, "Please choose a service time")
        if (s.location.isBlank()) put(BookingField.LOCATION, "Please enter a location")
        if (s.contactName.isBlank()) put(BookingField.CONTACT_NAME, "Please enter a contact name")
        val phone = s.contactPhone.trim()
        if (phone.length < 5) put(BookingField.CONTACT_PHONE, "Please enter a valid phone number or WeChat ID")
    }

    /** Create (new record) or Update (edit mode) in Room. */
    fun submit() {
        val s = _state.value
        val errors = validate(s)
        if (errors.isNotEmpty()) {
            _state.update { it.copy(errors = errors) }
            return
        }
        _state.update { it.copy(submitting = true) }
        viewModelScope.launch {
            val id = bookingRepository.save(
                BookingEntity(
                    id = s.bookingId,
                    kind = s.kind.name,
                    category = s.category.key,
                    serviceType = s.serviceType,
                    itemId = s.item?.id,
                    itemTitle = s.item?.title,
                    city = s.city.key,
                    date = s.date,
                    time = s.time,
                    location = s.location.trim(),
                    requirement = s.requirement.trim(),
                    contactName = s.contactName.trim(),
                    contactPhone = s.contactPhone.trim(),
                    status = s.status.name,
                    createdAt = s.createdAt ?: System.currentTimeMillis(),
                ),
            )
            _state.update { it.copy(submitting = false, submittedId = id) }
        }
    }
}
