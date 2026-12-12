from sqlalchemy import (
    Column, Integer, String, DateTime, ForeignKey,
    Enum, CheckConstraint, UniqueConstraint, text, Boolean, ARRAY, Text, Date, BigInteger
)
from sqlalchemy.orm import relationship, declarative_base
from sqlalchemy.sql import func
from sqlalchemy.dialects.postgresql import JSONB
from geoalchemy2 import Geometry

from app.graphql.enums.achievement_enum import AchievementType
from app.graphql.enums.organization_status import OrganizationStatus
from app.graphql.enums.project_status import ProjectStatus
from app.graphql.enums.reg_status import RegStatus
from app.graphql.enums.transaction_enum import TransactionType
from app.graphql.enums.user_role import UserRole

Base = declarative_base()


class User(Base):
    __tablename__ = 'users'

    id = Column(Integer, primary_key=True)
    name = Column(String(50), nullable=False)
    surname = Column(String(50), nullable=False)
    email = Column(String(100), unique=True, nullable=True)
    phone = Column(String(20), unique=True, nullable=False)
    password = Column(String(255), nullable=False)
    birth_date = Column(Date, nullable=False)
    role = Column(
        Enum(UserRole,
             name='user_role', native_enum=True, values_callable=lambda obj: [item.value for item in UserRole]),
        nullable=False,
        server_default='ВОЛОНТЕР'
    )
    avatar_url = Column(String(255))
    points = Column(Integer, nullable=False, server_default=text('0'))
    created_at = Column(DateTime(timezone=True), server_default=func.now())

    organized_projects = relationship("Project", back_populates="organizer")
    favorite_projects = relationship(
        "UserFavoriteProject",
        back_populates="user"
    )
    registrations = relationship("Registration", back_populates="user")
    achievements = relationship("UserAchievement", back_populates="user")
    rewards = relationship("UserReward", back_populates="user")
    transactions = relationship("PointTransaction", back_populates="user")
    organizations = relationship("Organization", back_populates="user")
    tokens = relationship("Token", back_populates="user")
    organizer_reviews = relationship("UserReview", back_populates="organizer", foreign_keys="UserReview.organizer_id")
    volunteer_reviews = relationship("UserReview", back_populates="volunteer", foreign_keys="UserReview.volunteer_id")
    achievement_progress = relationship("AchievementProgress", back_populates="user")
    certificates = relationship("Certificate", back_populates="user", lazy="selectin")

    __table_args__ = (
        CheckConstraint('points >= 0', name='points_non_negative'),
    )


class Organization(Base):
    __tablename__ = 'organizations'

    id = Column(Integer, primary_key=True, autoincrement=True)
    name = Column(String(100), nullable=False)
    description = Column(Text)
    contact_phone = Column(String(20))
    contact_email = Column(String(100), unique=True)
    documents = Column(ARRAY(Text))
    status = Column(
        Enum(OrganizationStatus,
             name='organization_status', native_enum=True, values_callable=lambda obj: [item.value for item in OrganizationStatus]),
        nullable=False,
        server_default='ОЖИДАЕТ'
    )
    created_by = Column(Integer, ForeignKey('users.id', ondelete='SET NULL'))
    created_at = Column(DateTime(timezone=True), server_default=func.now())

    user = relationship("User", back_populates="organizations", lazy="selectin")
    projects = relationship("Project", back_populates="organization")


class Category(Base):
    __tablename__ = 'categories'

    id = Column(Integer, primary_key=True)
    name = Column(String(50), unique=True, nullable=False)
    description = Column(String)

    projects = relationship("Project", back_populates="category")


class Tag(Base):
    __tablename__ = 'tags'

    id = Column(Integer, primary_key=True)
    name = Column(String(50), unique=True, nullable=False)

    projects = relationship(
        "ProjectTag",
        back_populates="tag"
    )


class Location(Base):
    __tablename__ = 'locations'

    id = Column(Integer, primary_key=True)
    address = Column(String, nullable=False)
    geom = Column(Geometry('POINT', srid=4326))

    projects = relationship("Project", back_populates="location")


class Project(Base):
    __tablename__ = 'projects'

    id = Column(Integer, primary_key=True)
    title = Column(String(255), nullable=False)
    description = Column(String, nullable=False)
    category_id = Column(Integer, ForeignKey('categories.id'))
    location_id = Column(Integer, ForeignKey('locations.id'))
    start_date = Column(DateTime(timezone=True), nullable=False)
    end_date = Column(DateTime(timezone=True), nullable=False)
    min_age = Column(Integer, CheckConstraint('min_age BETWEEN 14 AND 100 OR min_age IS NULL'))
    status = Column(Enum(ProjectStatus, name='project_status', nullable=False, server_default='ОЖИДАЕТСЯ',
                         values_callable=lambda obj: [item.value for item in ProjectStatus]))
    organizer_id = Column(Integer, ForeignKey('users.id'), nullable=False)
    organization_id = Column(Integer, ForeignKey('organizations.id'), nullable=False)
    max_participants = Column(Integer, nullable=False, default=0)
    image_url = Column(String(250))
    created_at = Column(DateTime(timezone=True), server_default=func.now())

    # Relationships
    category = relationship("Category", back_populates="projects", lazy="selectin")
    location = relationship("Location", back_populates="projects", lazy="selectin")
    organizer = relationship("User", back_populates="organized_projects", lazy="selectin")
    organization = relationship("Organization", back_populates="projects", lazy="selectin")
    tags = relationship("ProjectTag", back_populates="project", lazy="selectin")
    favorites = relationship(
        "UserFavoriteProject",
        back_populates="project"
    )
    registrations = relationship("Registration", back_populates="project", lazy="selectin")
    reviews = relationship("ProjectReview", back_populates="project", lazy="selectin")
    certificates = relationship("Certificate", back_populates="project", lazy="selectin")

    @property
    def pending_count(self):
        return len([r for r in self.registrations if r.status == RegStatus.PENDING])

    __table_args__ = (
        CheckConstraint('end_date > start_date', name='end_after_start'),
    )


class ProjectReview(Base):
    __tablename__ = 'project_reviews'

    id = Column(Integer, primary_key=True)
    project_id = Column(Integer, ForeignKey('projects.id'), nullable=False)
    user_id = Column(Integer, ForeignKey('users.id'), nullable=False)
    rating = Column(Integer, nullable=False)
    comment = Column(String)
    created_at = Column(DateTime(timezone=True), server_default=func.now())
    is_visible = Column(Boolean, nullable=False, default=False)

    project = relationship("Project", back_populates="reviews", lazy="selectin")
    user = relationship("User", lazy="selectin")

    __table_args__ = (
        CheckConstraint('rating BETWEEN 1 AND 5', name='valid_rating'),
    )

class UserReview(Base):
    __tablename__ = 'user_reviews'

    id = Column(Integer, primary_key=True)
    organizer_id = Column(Integer, ForeignKey('users.id'), nullable=False)
    volunteer_id = Column(Integer, ForeignKey('users.id'), nullable=False)
    rating = Column(Integer, nullable=False)
    comment = Column(String)
    created_at = Column(DateTime(timezone=True), server_default=func.now())
    is_visible = Column(Boolean, nullable=False, default=False)

    organizer = relationship("User", foreign_keys=[organizer_id], back_populates="organizer_reviews", lazy="selectin")
    volunteer = relationship("User", foreign_keys=[volunteer_id], back_populates="volunteer_reviews", lazy="selectin")
    __table_args__ = (
        CheckConstraint('rating BETWEEN 1 AND 5', name='valid_rating'),
    )


class ProjectTag(Base):
    __tablename__ = 'project_tags'

    project_id = Column(
        Integer,
        ForeignKey('projects.id', ondelete='CASCADE'),
        primary_key=True
    )
    tag_id = Column(
        Integer,
        ForeignKey('tags.id', ondelete='CASCADE'),
        primary_key=True
    )

    project = relationship("Project", back_populates="tags", lazy="selectin")
    tag = relationship("Tag", back_populates="projects", lazy="selectin")


class UserFavoriteProject(Base):
    __tablename__ = 'user_favorite_projects'

    user_id = Column(
        Integer,
        ForeignKey('users.id', ondelete='CASCADE'),
        primary_key=True
    )
    project_id = Column(
        Integer,
        ForeignKey('projects.id', ondelete='CASCADE'),
        primary_key=True
    )
    created_at = Column(DateTime(timezone=True), server_default=func.now())

    user = relationship("User", back_populates="favorite_projects", lazy="selectin")
    project = relationship("Project", back_populates="favorites", lazy="selectin")


class Registration(Base):
    __tablename__ = 'registrations'

    id = Column(Integer, primary_key=True)
    user_id = Column(Integer, ForeignKey('users.id'), nullable=False)
    project_id = Column(Integer, ForeignKey('projects.id'), nullable=False)
    registration_date = Column(DateTime(timezone=True), server_default=func.now())
    code = Column(String(12), unique=True, nullable=True)
    status = Column(
        Enum(RegStatus, name='registration_status',
             native_enum=True, values_callable=lambda obj: [item.value for item in RegStatus],
             nullable=False, server_default='ОЖИДАЕТСЯ'))
    confirmed_at = Column(DateTime(timezone=True), nullable=True)

    user = relationship("User", back_populates="registrations", lazy="selectin")
    project = relationship("Project", back_populates="registrations", lazy="selectin")

    __table_args__ = (
        UniqueConstraint('user_id', 'project_id', name='unique_registration'),
    )


class Achievement(Base):
    __tablename__ = 'achievements'

    id = Column(Integer, primary_key=True)
    name = Column(String(100), unique=True, nullable=False)
    description = Column(String, nullable=False)
    image_url = Column(String, nullable=False)
    type = Column(Enum(AchievementType, name='achievement_type', nullable=False, native_enum=True,
                   values_callable=lambda obj: [item.value for item in AchievementType]))
    criteria = Column(JSONB, nullable=False)

    users = relationship("UserAchievement", back_populates="achievement")
    progress = relationship("AchievementProgress", back_populates="achievement")

    __table_args__ = (
        CheckConstraint(
            """
            (type = 'ПРОЕКТЫ_ПО_КАТЕГОРИЯМ' AND criteria ? 'category' AND criteria ? 'required_count') OR
            (type = 'КОЛИЧЕСТВО_ПРОЕКТОВ' AND criteria ? 'total_required') OR
            (type = 'КОМБИНИРОВАННЫЕ' AND criteria ? 'required_categories') OR
            (type = 'СУММА_БАЛЛОВ' AND criteria ? 'threshold')
            """,
            name='check_criteria_by_type'
        ),
    )

class AchievementProgress(Base):
    __tablename__ = 'achievement_progress'

    user_id = Column(
        Integer,
        ForeignKey('users.id'),
        primary_key=True
    )
    achievement_id = Column(
        Integer,
        ForeignKey('achievements.id'),
        primary_key=True
    )
    current_count = Column(Integer, nullable=False, default=0)
    last_updated = Column(DateTime(timezone=True), server_default=func.now())

    user = relationship("User", back_populates="achievement_progress")
    achievement = relationship("Achievement", back_populates="progress")


class UserAchievement(Base):
    __tablename__ = 'user_achievements'

    user_id = Column(
        Integer,
        ForeignKey('users.id', ondelete='CASCADE'),
        primary_key=True
    )
    achievement_id = Column(
        Integer,
        ForeignKey('achievements.id', ondelete='CASCADE'),
        primary_key=True
    )
    awarded_at = Column(DateTime(timezone=True), server_default=func.now())

    user = relationship("User", back_populates="achievements", lazy="selectin")
    achievement = relationship("Achievement", back_populates="users", lazy="selectin")


class Reward(Base):
    __tablename__ = 'rewards'

    id = Column(Integer, primary_key=True)
    name = Column(String(100), unique=True, nullable=False)
    description = Column(String, nullable=False)
    image_url = Column(String, nullable=False)
    required_points = Column(Integer, CheckConstraint('required_points > 0'))
    count = Column(Integer, nullable=False)

    users = relationship("UserReward", back_populates="reward")


class UserReward(Base):
    __tablename__ = 'user_rewards'

    user_id = Column(
        Integer,
        ForeignKey('users.id', ondelete='CASCADE'),
        primary_key=True
    )
    reward_id = Column(
        Integer,
        ForeignKey('rewards.id', ondelete='CASCADE'),
        primary_key=True
    )
    redeemed_at = Column(DateTime(timezone=True), server_default=func.now())

    user = relationship("User", back_populates="rewards", lazy="selectin")
    reward = relationship("Reward", back_populates="users", lazy="selectin")


class PointTransaction(Base):
    __tablename__ = 'point_transactions'

    id = Column(Integer, primary_key=True)
    user_id = Column(Integer, ForeignKey('users.id'), nullable=False)
    amount = Column(Integer, nullable=False)
    type = Column(
        Enum(TransactionType, values_callable=lambda obj: [item.value for item in TransactionType],
             nullable=False, name='transaction_type'))
    description = Column(String)
    created_at = Column(DateTime(timezone=True), server_default=func.now())

    user = relationship("User", back_populates="transactions", lazy="selectin")


class Token(Base):
    __tablename__ = "tokens"

    id = Column(Integer, primary_key=True)
    token = Column(String, unique=True, index=True)
    user_id = Column(Integer, ForeignKey("users.id"))
    expires_at = Column(DateTime)
    is_revoked = Column(Boolean, default=False)

    user = relationship("User", back_populates="tokens", lazy="selectin")


class Ticket(Base):
    __tablename__ = 'tickets'

    id = Column(Integer, primary_key=True)
    user_id = Column(BigInteger, nullable=False)
    is_open = Column(Boolean, nullable=False, default=True, server_default='true')
    created_at = Column(DateTime(timezone=True), server_default=func.now())
    updated_at = Column(DateTime(timezone=True), onupdate=func.now())

    messages = relationship("TicketMessage", back_populates="ticket",
                            order_by="asc(TicketMessage.created_at)", lazy="selectin")


class TicketMessage(Base):
    __tablename__ = 'ticket_messages'

    id = Column(Integer, primary_key=True)
    ticket_id = Column(Integer, ForeignKey('tickets.id'), nullable=False)
    user_id = Column(BigInteger, nullable=False)
    message = Column(Text, nullable=False)
    created_at = Column(DateTime(timezone=True), server_default=func.now())

    ticket = relationship("Ticket", back_populates="messages", lazy="selectin")

class Certificate(Base):
    __tablename__ = 'certificates'

    id = Column(Integer, primary_key=True)
    user_id = Column(Integer, ForeignKey('users.id'), nullable=False)
    project_id = Column(Integer, ForeignKey('projects.id'), nullable=False)
    file_url = Column(String(255), nullable=False)
    created_at = Column(DateTime(timezone=True), server_default=func.now())

    user = relationship("User", back_populates="certificates")
    project = relationship("Project", back_populates="certificates")

class PasswordResetCode(Base):
    __tablename__ = 'password_reset_codes'

    id = Column(Integer, primary_key=True)
    phone = Column(String(20), nullable=False)
    code = Column(String(6), nullable=False)
    created_at = Column(DateTime(timezone=True), server_default=func.now())
    expires_at = Column(DateTime(timezone=True), nullable=False)
    used = Column(Boolean, default=False)