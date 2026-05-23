package com.jrockgym.app.ui.members

import android.app.Application
import androidx.lifecycle.*
import com.jrockgym.app.data.database.GymDatabase
import com.jrockgym.app.data.database.entity.Member
import com.jrockgym.app.data.repository.MemberRepository
import kotlinx.coroutines.launch

class MembersViewModel(application: Application) : AndroidViewModel(application) {
    private val repo = MemberRepository(GymDatabase.getDatabase(application).memberDao())

    val allMembers = repo.allMembers

    private val _searchQuery = MutableLiveData<String>("")
    val displayedMembers: LiveData<List<Member>> = _searchQuery.switchMap { q ->
        if (q.isBlank()) repo.activeMembers else repo.searchMembers(q)
    }

    fun search(query: String) { _searchQuery.value = query }

    fun deleteMember(member: Member) = viewModelScope.launch { repo.deleteMember(member) }
    fun deactivateMember(id: Long) = viewModelScope.launch { repo.deactivateMember(id) }
}
