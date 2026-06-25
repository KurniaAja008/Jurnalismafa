package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class ScholasticViewModel(private val repository: ScholasticRepository) : ViewModel() {

    // Main States
    val publishedArticles: StateFlow<List<Article>> = repository.publishedArticles
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val draftArticles: StateFlow<List<Article>> = repository.draftArticles
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allSubscribers: StateFlow<List<Subscriber>> = repository.allSubscribers
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val recentActivityLogs: StateFlow<List<ActivityLog>> = repository.recentActivityLogs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Selected Article for Detail Screen
    private val _selectedArticleId = MutableStateFlow<Int?>(null)
    val selectedArticleId: StateFlow<Int?> = _selectedArticleId.asStateFlow()

    val selectedArticle: StateFlow<Article?> = _selectedArticleId
        .flatMapLatest { id ->
            if (id != null) repository.getArticleById(id) else flowOf(null)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val selectedArticleComments: StateFlow<List<Comment>> = _selectedArticleId
        .flatMapLatest { id ->
            if (id != null) repository.getCommentsForArticle(id) else flowOf(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        prepopulateIfNeeded()
    }

    fun selectArticle(id: Int) {
        _selectedArticleId.value = id
    }

    private fun prepopulateIfNeeded() {
        viewModelScope.launch(Dispatchers.IO) {
            // Check if articles table is empty by waiting for the flow's first emission
            val articles = repository.publishedArticles.first()
            if (articles.isEmpty()) {
                // Pre-populate Articles
                val art1Id = repository.insertArticle(
                    Article(
                        title = "Debate Team Secures Regional Championship",
                        summary = "After a grueling three-day tournament, our varsity debate team emerged victorious against 16 other regional high schools.",
                        content = "Our school's varsity debate team secured the Regional Championship title this past weekend in a stunning series of debates. Led by senior captain Clara Oswald and junior Liam Henderson, the team argued both sides of complex environmental policies with peerless eloquence and deep analytical rigor.\n\nThe final round, held at the civic auditorium, was packed with students, teachers, and parents cheering on the finalists. The topic was 'Whether municipal governments should implement mandatory zero-waste initiatives.' After a fierce 90-minute debate, the judges awarded our school a unanimous 5-0 decision.\n\n'We spent countless nights preparing,' said Oswald, holding the gold trophy high. 'It was a total team effort, and we're ready to take this momentum to the state finals next month.' Coach Jenkins praised the team's academic dedication and poise under pressure.",
                        category = "School Events",
                        authorName = "Eleanor Vance",
                        authorAvatarUrl = "https://images.unsplash.com/photo-1494790108377-be9c29b29330?q=80&w=200",
                        featuredImageUrl = "https://images.unsplash.com/photo-1541339907198-e08756dedf3f?q=80&w=800",
                        timestamp = System.currentTimeMillis() - 3600000 * 2, // 2 hours ago
                        likes = 124,
                        commentsCount = 3
                    )
                ).toInt()

                val art2Id = repository.insertArticle(
                    Article(
                        title = "The Renaissance of Student Art in the West Wing",
                        summary = "An inside look at the new immersive mural project transforming the school's oldest corridor into a living canvas.",
                        content = "The West Wing corridor, historically known for its bare white walls, is undergoing a colorful renaissance. Under the direction of art instructor Ms. Gable, over forty student volunteers have begun painting a 200-foot mural that tells the story of our school's history and diverse student life.\n\nFeaturing vibrant geometric patterns, portraits of historical figures, and representations of academic and athletic pursuits, the mural has quickly become a center of attention.\n\n'It's about leaving a permanent, positive mark on the school,' says sophomore artist Marcus Alvarez. The project is expected to be completed by the upcoming Spring Gala, where parents and alumni are invited to add their own handprints.",
                        category = "Student Life",
                        authorName = "Eleanor Vance",
                        authorAvatarUrl = "https://images.unsplash.com/photo-1494790108377-be9c29b29330?q=80&w=200",
                        featuredImageUrl = "https://images.unsplash.com/photo-1498243691581-b145c3f54a5a?q=80&w=800",
                        timestamp = System.currentTimeMillis() - 3600000 * 12, // 12 hours ago
                        likes = 87,
                        commentsCount = 1
                    )
                ).toInt()

                val art3Id = repository.insertArticle(
                    Article(
                        title = "Annual Science Fair Redefines Student Innovation",
                        summary = "From biodegradable polymers to robotic limbs, this year's exhibits show an incredible leap in scientific ingenuity.",
                        content = "This year's Annual Science Fair was nothing short of a scientific revolution. Students from all grades packed the main gym with interactive booths, demonstrating months of experimental research and engineering design.\n\nThe grand prize was awarded to juniors Maya Patel and Ryan Kim for their project on 'Mycelium-Based Biodegradable Packaging.' Using local mushroom spores, they created a fully compostable alternative to styrofoam that degrades in just ten days.\n\nOther notable entries included an AI-powered sign language translator and a low-cost water purification system for rural communities. Judge Dr. Aris from the state science institute commented: 'The caliber of research here rivals many college level projects. These students are truly the leaders of tomorrow.'",
                        category = "Academics",
                        authorName = "Eleanor Vance",
                        authorAvatarUrl = "https://images.unsplash.com/photo-1494790108377-be9c29b29330?q=80&w=200",
                        featuredImageUrl = "https://images.unsplash.com/photo-1532094349884-543bc11b234d?q=80&w=800",
                        timestamp = System.currentTimeMillis() - 3600000 * 24, // 1 day ago
                        likes = 215,
                        commentsCount = 4
                    )
                ).toInt()

                val art4Id = repository.insertArticle(
                    Article(
                        title = "Spring Athletic Kickoff: Tigers Dominate Season Opener",
                        summary = "Our varsity track and field team sweeps the relay events in a spectacular performance against the city's top rivals.",
                        content = "The spring athletic season is officially underway, and our varsity track team has already set the gold standard. In the city-wide opening meet on Wednesday, the Tigers dominated the relay events, securing first place in both the 4x100m and 4x400m races.\n\nAnchor runner David Chen delivered a breathtaking final leg, overtaking his rival in the final 10 meters to secure victory. 'The team chemistry is at an all-time high,' David remarked post-race.\n\nWith key meets approaching, coach Thomas is highly optimistic. 'We've been training through rain and cold, and it is showing in our endurance and mental toughness.'",
                        category = "Sports",
                        authorName = "Liam Henderson",
                        authorAvatarUrl = "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?q=80&w=200",
                        featuredImageUrl = "https://images.unsplash.com/photo-1502086223501-7ea6ecd79368?q=80&w=800",
                        timestamp = System.currentTimeMillis() - 3600000 * 48, // 2 days ago
                        likes = 95,
                        commentsCount = 2
                    )
                ).toInt()

                // Pre-populate comments
                // Debate comments
                repository.insertComment(Comment(articleId = art1Id, authorName = "Sarah Jenkins", authorAvatarUrl = "https://images.unsplash.com/photo-1438761681033-6461ffad8d80?q=80&w=200", content = "Incredibly proud of Clara and Liam! You represented us beautifully!", timestamp = System.currentTimeMillis() - 7200000))
                repository.insertComment(Comment(articleId = art1Id, authorName = "Tyler Durden", authorAvatarUrl = "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?q=80&w=200", content = "That zero-waste debate was intense! Liam's rebuttal was unmatched.", timestamp = System.currentTimeMillis() - 5400000))
                repository.insertComment(Comment(articleId = art1Id, authorName = "Principal Vance", authorAvatarUrl = "https://images.unsplash.com/photo-1438761681033-6461ffad8d80?q=80&w=200", content = "A stellar achievement for our school's debate program. Well done!", timestamp = System.currentTimeMillis() - 1800000))

                // Art comments
                repository.insertComment(Comment(articleId = art2Id, authorName = "Ms. Gable", authorAvatarUrl = "https://images.unsplash.com/photo-1494790108377-be9c29b29330?q=80&w=200", content = "The dedication of these students is inspiring. Please drop by the corridor to see their progress!", timestamp = System.currentTimeMillis() - 3600000 * 6))

                // Science comments
                repository.insertComment(Comment(articleId = art3Id, authorName = "Ryan Kim", authorAvatarUrl = "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?q=80&w=200", content = "Thanks for the feature! Maya and I are happy to answer any questions about the mycelium project.", timestamp = System.currentTimeMillis() - 3600000 * 20))

                // Pre-populate subscribers
                repository.insertSubscriber(Subscriber(name = "Eleanor Vance", email = "eleanor.vance@scholasticpost.com", subscriptionDate = "2026-06-01", status = "Active"))
                repository.insertSubscriber(Subscriber(name = "Sarah Jenkins", email = "sarah.j@scholasticpost.com", subscriptionDate = "2026-06-05", status = "Active"))
                repository.insertSubscriber(Subscriber(name = "Liam Henderson", email = "liam.h@school.edu", subscriptionDate = "2026-06-08", status = "Active"))
                repository.insertSubscriber(Subscriber(name = "Clara Oswald", email = "clara.o@time.com", subscriptionDate = "2026-06-12", status = "Pending"))
                repository.insertSubscriber(Subscriber(name = "Marcus Alvarez", email = "marcus.a@art.org", subscriptionDate = "2026-06-15", status = "Inactive"))
                repository.insertSubscriber(Subscriber(name = "Maya Patel", email = "maya.p@sciencefair.org", subscriptionDate = "2026-06-18", status = "Active"))
                repository.insertSubscriber(Subscriber(name = "Ryan Kim", email = "ryan.k@sciencefair.org", subscriptionDate = "2026-06-19", status = "Active"))
                repository.insertSubscriber(Subscriber(name = "David Chen", email = "david.c@tigers.edu", subscriptionDate = "2026-06-20", status = "Active"))
                repository.insertSubscriber(Subscriber(name = "Coach Thomas", email = "thomas.c@tigers.edu", subscriptionDate = "2026-06-21", status = "Pending"))
                repository.insertSubscriber(Subscriber(name = "Ms. Gable", email = "gable.a@school.edu", subscriptionDate = "2026-06-22", status = "Active"))
                repository.insertSubscriber(Subscriber(name = "Professor Aris", email = "aris.m@state.edu", subscriptionDate = "2026-06-23", status = "Active"))

                // Pre-populate activity logs
                repository.insertActivityLog(ActivityLog(description = "Eleanor Vance published 'Debate Team Secures Regional Championship'", timeAgo = "2 hours ago", category = "story"))
                repository.insertActivityLog(ActivityLog(description = "Sarah Jenkins commented on 'Debate Team Secures Regional Championship'", timeAgo = "2 hours ago", category = "comment"))
                repository.insertActivityLog(ActivityLog(description = "New subscriber added: Professor Aris (aris.m@state.edu)", timeAgo = "1 day ago", category = "subscriber"))
                repository.insertActivityLog(ActivityLog(description = "Eleanor Vance created a draft: 'Editorial: The Future of Hybrid Learning'", timeAgo = "2 days ago", category = "story"))
                repository.insertActivityLog(ActivityLog(description = "System initialized with pre-populated educational content", timeAgo = "3 days ago", category = "system"))
            }
        }
    }

    // Interactive Actions
    fun submitStory(
        title: String,
        summary: String,
        content: String,
        category: String,
        author: String,
        isDraft: Boolean
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            val defaultImgUrl = when (category) {
                "Student Life" -> "https://images.unsplash.com/photo-1498243691581-b145c3f54a5a?q=80&w=800"
                "School Events" -> "https://images.unsplash.com/photo-1541339907198-e08756dedf3f?q=80&w=800"
                "Academics" -> "https://images.unsplash.com/photo-1532094349884-543bc11b234d?q=80&w=800"
                "Sports" -> "https://images.unsplash.com/photo-1502086223501-7ea6ecd79368?q=80&w=800"
                else -> "https://images.unsplash.com/photo-1523050854058-8df90110c9f1?q=80&w=800"
            }

            val article = Article(
                title = title,
                summary = summary,
                content = content,
                category = category,
                authorName = author,
                authorAvatarUrl = "https://images.unsplash.com/photo-1494790108377-be9c29b29330?q=80&w=200",
                featuredImageUrl = defaultImgUrl,
                timestamp = System.currentTimeMillis(),
                isDraft = isDraft
            )

            val insertedId = repository.insertArticle(article)

            val actionName = if (isDraft) "saved a draft: '$title'" else "published a new article: '$title'"
            repository.insertActivityLog(
                ActivityLog(
                    description = "$author $actionName",
                    timeAgo = "Just now",
                    category = "story"
                )
            )
        }
    }

    fun submitComment(articleId: Int, author: String, content: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val comment = Comment(
                articleId = articleId,
                authorName = author,
                authorAvatarUrl = "https://images.unsplash.com/photo-1438761681033-6461ffad8d80?q=80&w=200",
                content = content,
                timestamp = System.currentTimeMillis()
            )
            repository.insertComment(comment)
            repository.insertActivityLog(
                ActivityLog(
                    description = "$author commented on article",
                    timeAgo = "Just now",
                    category = "comment"
                )
            )
        }
    }

    fun likeArticle(articleId: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.incrementLikes(articleId)
        }
    }

    fun addSubscriber(name: String, email: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val subscriber = Subscriber(
                name = name,
                email = email,
                subscriptionDate = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault()).format(java.util.Date()),
                status = "Active"
            )
            repository.insertSubscriber(subscriber)
            repository.insertActivityLog(
                ActivityLog(
                    description = "New subscriber: $name ($email)",
                    timeAgo = "Just now",
                    category = "subscriber"
                )
            )
        }
    }

    fun deleteSubscriber(subscriber: Subscriber) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.deleteSubscriber(subscriber)
            repository.insertActivityLog(
                ActivityLog(
                    description = "Subscribed removed: ${subscriber.name}",
                    timeAgo = "Just now",
                    category = "system"
                )
            )
        }
    }

    fun toggleSubscriberStatus(subscriber: Subscriber) {
        viewModelScope.launch(Dispatchers.IO) {
            val newStatus = when (subscriber.status) {
                "Active" -> "Inactive"
                "Inactive" -> "Pending"
                else -> "Active"
            }
            repository.insertSubscriber(subscriber.copy(status = newStatus))
            repository.insertActivityLog(
                ActivityLog(
                    description = "Subscriber ${subscriber.name} status updated to $newStatus",
                    timeAgo = "Just now",
                    category = "system"
                )
            )
        }
    }
}

class ScholasticViewModelFactory(private val repository: ScholasticRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ScholasticViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return ScholasticViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
