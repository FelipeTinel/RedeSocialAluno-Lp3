import { Component } from '@angular/core';

interface MockPost {
  id: number;
  authorName: string;
  authorHandle: string;
  courseLabel: string;
  timeAgo: string;
  content: string;
  likes: number;
}

@Component({
  selector: 'app-home-page',
  templateUrl: './home-page.html',
})
export class HomePage {
  protected readonly mockPosts: MockPost[] = [
    {
      id: 1,
      authorName: 'Marina Souza',
      authorHandle: '@marina.si',
      courseLabel: 'Sistemas de Informação • 5º sem.',
      timeAgo: 'há 15 min',
      content:
        'Alguém montando grupo de estudo para modelagem de dados e APIs REST nessa semana?',
      likes: 18,
    },
    {
      id: 2,
      authorName: 'Lucas Almeida',
      authorHandle: '@lucas.eng',
      courseLabel: 'Engenharia de Computação • 3º sem.',
      timeAgo: 'há 1 h',
      content:
        'Finalizando os componentes da interface no Angular e organizando as rotas do projeto.',
      likes: 24,
    },
  ];
}
