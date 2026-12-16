import { Routes } from '@angular/router';
import { authGuard } from './features/auth/guards/auth.guard';
import { HomePage } from './features/feed/components/home-page/home-page';
import { Login } from './features/auth/components/login/login';
import { Register } from './features/auth/components/register/register';
import { NotificationList } from './features/notification/components/notification-list/notification-list';
import { PostDetail } from './features/posts/components/post-detail/post-detail';
import { EditProfile } from './features/students/components/edit-profile/edit-profile';
import { StudentList } from './features/students/components/student-list/student-list';
import { UserProfile } from './features/students/components/user-profile/user-profile';
import { StudyGroupDetail } from './features/study-groups/components/study-group-detail/study-group-detail';
import { StudyGroupForm } from './features/study-groups/components/study-group-form/study-group-form';
import { StudyGroupList } from './features/study-groups/components/study-group-list/study-group-list';

// rotas da aplicação
export const routes: Routes = [
  // feed inicial
  { path: '', component: HomePage },
  // rotas de autenticação
  { path: 'login', component: Login },
  { path: 'register', component: Register },
  // rotas de grupos de estudo
  { path: 'study-groups', component: StudyGroupList },
  { path: 'study-groups/new', component: StudyGroupForm, canActivate: [authGuard] },
  { path: 'study-groups/edit/:id', component: StudyGroupForm, canActivate: [authGuard] },
  { path: 'study-groups/:id', component: StudyGroupDetail },
  // rotas de alunos e perfil
  { path: 'students', component: StudentList },
  { path: 'students/:id', component: UserProfile },   
  { path: 'user-profile', component: UserProfile, canActivate: [authGuard] },
  { path: 'edit-profile', component: EditProfile, canActivate: [authGuard] },
  // rota de notificações
  { path: 'notifications', component: NotificationList, canActivate: [authGuard] },
  // detalhe da postagem
  { path: 'posts/:id', component: PostDetail },
  // redireciona rotas inválidas
  { path: '**', redirectTo: '' },
];
